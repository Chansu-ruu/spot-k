package com.barabara.phase1

import com.barabara.app.di.LearningCompositionRoot
import com.barabara.core.application.*
import com.barabara.core.model.*
import com.barabara.testfixtures.*
import java.time.Instant

fun learningFlowTests(): List<Pair<String, () -> Unit>> = listOf(
    "restore_requested_during_a_write_is_retried_after_the_write" to {
        val gate = LearningOperationGate()
        val first = checkNotNull(gate.begin(LearningOperation.RESTORE))
        gate.finish(first, true)
        val write = checkNotNull(gate.begin(LearningOperation.REVIEW))
        check(gate.begin(LearningOperation.RESTORE) == null)
        check(gate.finish(write, true) == true)
        check(gate.begin(LearningOperation.START) == null)
        val restore = checkNotNull(gate.begin(LearningOperation.RESTORE))
        gate.finish(restore, true)
        check(gate.begin(LearningOperation.START) != null)
    },
    "learning_commands_wait_for_restore_and_never_overlap" to {
        val gate = LearningOperationGate()
        check(gate.begin(LearningOperation.START) == null)
        val restore = checkNotNull(gate.begin(LearningOperation.RESTORE))
        check(gate.begin(LearningOperation.START) == null)
        gate.finish(restore, false)
        check(gate.begin(LearningOperation.REVIEW) == null)
        val retry = checkNotNull(gate.begin(LearningOperation.RESTORE))
        gate.finish(retry, true)
        val review = checkNotNull(gate.begin(LearningOperation.REVIEW))
        check(gate.begin(LearningOperation.START) == null)
        gate.finish(restore, true)
        check(gate.begin(LearningOperation.START) == null)
        gate.finish(review, true)
        check(gate.begin(LearningOperation.START) != null)
    },
    "undo_restores_progress_queue_and_invalidates_old_answer" to {
        val repo = InMemoryLearningRepository(); val ids = SequentialIdentifiers(); val clock = FixedClock(Instant.EPOCH)
        val sign = Sign(SignId("a"), 1, SignCategory.SHOPPING, Difficulty.EASY, "약국", null)
        val session = StartSessionUseCase(repo, FixtureContent(listOf(sign)), clock, ids, SessionPlanner(DeterministicRandom())).execute(null)
        val exp = checkNotNull(session.currentExposure())
        val eventId = ids.newEventId()
        val committed = CommitReviewUseCase(repo, clock, ids, ReviewSchedulePolicy()).execute(eventId, session.id,
            exp.id, exp.signId, ReviewChoice.LEARN) as CommitReviewResult.Committed
        check(committed.undoSnapshot != null)
        val restored = UndoLastReviewUseCase(repo).execute(checkNotNull(committed.undoSnapshot))
        check(restored == session)
        check(repo.inTransaction { progressFor(sign.id) } == CardProgress())
        check(CommitReviewUseCase(repo, clock, ids, ReviewSchedulePolicy()).execute(eventId, session.id,
            exp.id, exp.signId, ReviewChoice.LEARN) is CommitReviewResult.StaleExposure)
        check(runCatching { UndoLastReviewUseCase(repo).execute(checkNotNull(committed.undoSnapshot)) }.isFailure)
    },
    "saved_review_uses_only_unknown_words_and_does_not_add_repeats" to {
        val repo = InMemoryLearningRepository(); val ids = SequentialIdentifiers(); val clock = FixedClock(Instant.EPOCH)
        val signs = listOf("a", "b").map { Sign(SignId(it), 1, SignCategory.SHOPPING, Difficulty.EASY, "약국", null) }
        repo.inTransaction { saveProgress(signs[0].id, CardProgress(LearningState.LEARNING, lastReviewedAt = Instant.EPOCH)) }
        val session = StartSessionUseCase(repo, FixtureContent(signs), clock, ids, SessionPlanner(DeterministicRandom()))
            .execute(null, savedOnly = true)
        check(session.baseSignIds == listOf(signs[0].id))
        check(session.mode == SessionMode.SAVED)
        val exp = checkNotNull(session.currentExposure())
        val next = (CommitReviewUseCase(repo, clock, ids, ReviewSchedulePolicy()).execute(ids.newEventId(),
            session.id, exp.id, exp.signId, ReviewChoice.LEARN) as CommitReviewResult.Committed).session
        check(next.queue.size == 1)
        check(next.status == SessionStatus.COMPLETED && next.pendingMeaning != null)
        check(LoadActiveSessionUseCase(repo).execute() == next)
    },
    "early_practice_keeps_the_previous_due_date_and_streak" to {
        val repo = InMemoryLearningRepository(); val ids = SequentialIdentifiers(); val clock = FixedClock(Instant.EPOCH)
        val sign = Sign(SignId("a"), 1, SignCategory.SHOPPING, Difficulty.EASY, "약국", null)
        val progress = CardProgress(LearningState.REVIEW, 3, Instant.EPOCH.plusSeconds(86400), Instant.EPOCH)
        repo.inTransaction { saveProgress(sign.id, progress) }
        val s = StartSessionUseCase(repo, FixtureContent(listOf(sign)), clock, ids, SessionPlanner(DeterministicRandom())).execute(null)
        check(s.mode == SessionMode.PRACTICE)
        val exp = checkNotNull(s.currentExposure())
        CommitReviewUseCase(repo, clock, ids, ReviewSchedulePolicy()).execute(ids.newEventId(), s.id, exp.id, sign.id, ReviewChoice.KNOW)
        val after = repo.inTransaction { progressFor(sign.id) }
        check(after.dueAt == progress.dueAt && after.knowStreak == 3)
    },
    "unknown_word_is_committed_before_its_meaning_is_acknowledged" to {
        val repo = InMemoryLearningRepository()
        val clock = FixedClock(Instant.EPOCH)
        val ids = SequentialIdentifiers()
        val sign = Sign(SignId("one"), 1, SignCategory.SHOPPING, Difficulty.EASY, "약국", null)
        val session = StartSessionUseCase(repo, FixtureContent(listOf(sign)), clock, ids,
            SessionPlanner(DeterministicRandom())).execute(null)
        val exp = checkNotNull(session.currentExposure())
        val result = CommitReviewUseCase(repo, clock, ids, ReviewSchedulePolicy()).execute(
            ids.newEventId(), session.id, exp.id, sign.id, ReviewChoice.LEARN) as CommitReviewResult.Committed
        check(result.session.pendingMeaning == sign.id)
        check(LoadActiveSessionUseCase(repo).execute()?.pendingMeaning == sign.id)
        check(repo.inTransaction { progressFor(sign.id).state } == LearningState.LEARNING)
        val acknowledged = AcknowledgeMeaningUseCase(repo).execute(session.id)
        check(acknowledged.pendingMeaning == null)
    },
    "pending_meaning_prevents_another_card_from_being_committed" to {
        val repo = InMemoryLearningRepository(); val ids = SequentialIdentifiers(); val clock = FixedClock(Instant.EPOCH)
        val signs = listOf("a", "b").map { Sign(SignId(it), 1, SignCategory.SHOPPING, Difficulty.EASY, "약국", null) }
        val s = StartSessionUseCase(repo, FixtureContent(signs), clock, ids, SessionPlanner(DeterministicRandom())).execute(null)
        val commit = CommitReviewUseCase(repo, clock, ids, ReviewSchedulePolicy())
        val first = checkNotNull(s.currentExposure())
        val next = (commit.execute(ids.newEventId(), s.id, first.id, first.signId, ReviewChoice.LEARN) as CommitReviewResult.Committed).session
        val exp = checkNotNull(next.currentExposure())
        check(commit.execute(ids.newEventId(), s.id, exp.id, exp.signId, ReviewChoice.KNOW) is CommitReviewResult.StaleExposure)
    },
)
