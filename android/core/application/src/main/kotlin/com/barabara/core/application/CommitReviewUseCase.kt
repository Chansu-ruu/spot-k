package com.barabara.core.application

import com.barabara.core.model.EventId
import com.barabara.core.model.LearningSession
import com.barabara.core.model.ReviewChoice
import com.barabara.core.model.ReviewEvent
import com.barabara.core.model.SessionId
import com.barabara.core.model.SignId

sealed interface CommitReviewResult {
    data class Committed(val session: LearningSession, val undoSnapshot: ReviewUndoSnapshot? = null) : CommitReviewResult
    data class AlreadyCommitted(val session: LearningSession) : CommitReviewResult
    data object SessionNotFound : CommitReviewResult
    data object StaleExposure : CommitReviewResult
}

class CommitReviewUseCase(
    private val repository: LearningRepository,
    private val clock: Clock,
    private val identifiers: IdentifierGenerator,
    private val schedulePolicy: ReviewSchedulePolicy,
) {
    fun execute(
        eventId: EventId,
        sessionId: SessionId,
        exposureId: com.barabara.core.model.ExposureId,
        signId: SignId,
        choice: ReviewChoice,
    ): CommitReviewResult = repository.inTransaction {
        val existing = event(eventId)
        if (existing?.voided == true) return@inTransaction CommitReviewResult.StaleExposure
        if (existing != null) {
            return@inTransaction session(existing.sessionId)?.let(CommitReviewResult::AlreadyCommitted)
                ?: CommitReviewResult.SessionNotFound
        }

        val session = session(sessionId) ?: return@inTransaction CommitReviewResult.SessionNotFound
        if (session.pendingMeaning != null || session.status != com.barabara.core.model.SessionStatus.ACTIVE) {
            return@inTransaction CommitReviewResult.StaleExposure
        }
        val exposure = session.currentExposure()
        if (exposure == null || exposure.id != exposureId || exposure.signId != signId) {
            return@inTransaction CommitReviewResult.StaleExposure
        }

        val now = clock.now()
        val previous = progressFor(signId)
        val earlyPractice = session.mode == com.barabara.core.model.SessionMode.PRACTICE && previous.dueAt?.isAfter(now) == true
        val scheduled = schedulePolicy.apply(
            previous = previous,
            choice = choice,
            repeatedInCurrentSession = exposure.isRepeat,
            reviewedAt = now,
        )
        val updatedProgress = if (earlyPractice && choice == ReviewChoice.KNOW) previous.copy(lastReviewedAt = now) else scheduled
        val updatedQueue = if (choice == ReviewChoice.LEARN && !exposure.isRepeat && session.mode != com.barabara.core.model.SessionMode.SAVED) {
            RepeatScheduler.scheduleAfterThreeOthers(
                queue = session.queue,
                currentCursor = session.cursor,
                signId = signId,
                repeatId = identifiers.newExposureId("repeat"),
            )
        } else {
            session.queue
        }
        val updatedSession = session.advance(updatedQueue, now).copy(
            pendingMeaning = signId.takeIf { choice == ReviewChoice.LEARN },
        )
        saveProgress(signId, updatedProgress)
        appendEvent(ReviewEvent(eventId, sessionId, exposureId, signId, choice, now))
        saveSession(updatedSession)
        CommitReviewResult.Committed(updatedSession, ReviewUndoSnapshot(session, previous, eventId, updatedSession))
    }
}

class AcknowledgeMeaningUseCase(private val repository: LearningRepository) {
    fun execute(sessionId: SessionId): LearningSession = repository.inTransaction {
        val current = checkNotNull(session(sessionId)) { "Session not found." }
        current.copy(pendingMeaning = null).also(::saveSession)
    }
}

/** An undo is valid only while this exact answer remains the latest session transition. */
data class ReviewUndoSnapshot(
    val before: LearningSession,
    val previousProgress: com.barabara.core.model.CardProgress,
    val eventId: EventId,
    val after: LearningSession,
)

class UndoLastReviewUseCase(private val repository: LearningRepository) {
    fun execute(snapshot: ReviewUndoSnapshot): LearningSession = repository.inTransaction {
        val event = checkNotNull(event(snapshot.eventId)) { "This answer has already been undone." }
        check(!event.voided) { "This answer has already been undone." }
        val current = checkNotNull(session(snapshot.before.id))
        check(current == snapshot.after || current == snapshot.after.copy(pendingMeaning = null)) { "A later action cannot be undone." }
        check(activeSession()?.let { it.id == current.id } ?: (current.status == com.barabara.core.model.SessionStatus.COMPLETED))
        saveProgress(event.signId, snapshot.previousProgress)
        voidEvent(snapshot.eventId)
        saveSession(snapshot.before)
        snapshot.before
    }
}
