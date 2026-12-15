package com.barabara.phase1

import com.barabara.app.di.LearningCompositionRoot
import com.barabara.core.application.CommitReviewResult
import com.barabara.core.application.RepeatScheduler
import com.barabara.core.application.ReviewSchedulePolicy
import com.barabara.core.application.SignCategoryClassifier
import com.barabara.core.application.SwipeGestureInterpreter
import com.barabara.core.application.SessionPlanner
import com.barabara.core.application.TierCalculator
import com.barabara.core.application.LearnerProfilePort
import com.barabara.core.application.QuizEngine
import com.barabara.core.application.CaptureSignUseCase
import com.barabara.core.application.CapturedSignPort
import com.barabara.core.application.KoreanTextRecognitionPort
import com.barabara.core.application.RecognizedSignText
import com.barabara.core.application.SavedCapture
import com.barabara.core.application.SavedPocketPort
import com.barabara.core.application.ToggleSavedPocketUseCase
import com.barabara.core.application.UpdateLearnerProfileUseCase
import com.barabara.core.application.LoadSavedPocketUseCase
import com.barabara.core.application.LearningStatsUseCase
import com.barabara.core.application.LoadActiveSessionUseCase
import com.barabara.core.application.LoadLearnerProfileUseCase
import com.barabara.core.application.CapturedSignCollectionPort
import com.barabara.core.application.LoadCapturedSignCollectionUseCase
import com.barabara.core.model.CardProgress
import com.barabara.core.model.CapturedSignCategory
import com.barabara.core.model.CollectionTier
import com.barabara.core.model.LearnerProfile
import com.barabara.core.model.SavedPocketEntry
import com.barabara.core.model.CapturedSign
import com.barabara.core.model.QuizMode
import com.barabara.core.model.Difficulty
import com.barabara.core.model.EventId
import com.barabara.core.model.Exposure
import com.barabara.core.model.ExposureId
import com.barabara.core.model.LearningState
import com.barabara.core.model.LocaleTag
import com.barabara.core.model.ReviewChoice
import com.barabara.core.model.LearningSession
import com.barabara.core.model.SessionStatus
import com.barabara.core.model.SessionId
import com.barabara.core.model.Sign
import com.barabara.core.model.SignCategory
import com.barabara.core.model.SignId
import com.barabara.core.model.TargetRegion
import com.barabara.testfixtures.DeterministicRandom
import com.barabara.testfixtures.FixedClock
import com.barabara.testfixtures.FixtureContent
import com.barabara.testfixtures.InMemoryLearningRepository
import com.barabara.testfixtures.SequentialIdentifiers
import com.spotk.platform.BundledSignContentAdapter
import com.spotk.platform.DemoLearningRepository
import java.time.Instant
import java.time.temporal.ChronoUnit

private val now: Instant = Instant.parse("2026-10-21T00:00:00Z")

private fun sign(id: String, difficulty: Difficulty = Difficulty.EASY): Sign = Sign(
    id = SignId(id),
    contentVersion = 1,
    category = SignCategory.FOOD_AND_CAFES,
    difficulty = difficulty,
    targetTextKo = "카페",
    targetRegion = TargetRegion(0.1, 0.1, 0.8, 0.8),
)

private fun assertEquals(expected: Any?, actual: Any?, message: String = "") {
    check(expected == actual) { "Expected <$expected>, actual <$actual>. $message" }
}

private fun assertTrue(value: Boolean, message: String = "") {
    check(value) { "Expected true. $message" }
}

private fun locale_resolves_supported_languages_without_machine_translation() {
    assertEquals("ja", LocaleTag.parse("ja-JP").resolvedForContent().value)
    assertEquals("en", LocaleTag.parse("fr-FR").resolvedForContent().value)
}

private fun review_policy_uses_one_three_seven_fourteen_day_intervals() {
    val policy = ReviewSchedulePolicy()
    val first = policy.apply(CardProgress(), ReviewChoice.KNOW, false, now)
    val second = policy.apply(first, ReviewChoice.KNOW, false, now)
    val third = policy.apply(second, ReviewChoice.KNOW, false, now)
    val fourth = policy.apply(third, ReviewChoice.KNOW, false, now)
    assertEquals(now.plus(1, ChronoUnit.DAYS), first.dueAt)
    assertEquals(now.plus(3, ChronoUnit.DAYS), second.dueAt)
    assertEquals(now.plus(7, ChronoUnit.DAYS), third.dueAt)
    assertEquals(now.plus(14, ChronoUnit.DAYS), fourth.dueAt)
    val relearned = policy.apply(fourth, ReviewChoice.LEARN, false, now)
    assertEquals(LearningState.LEARNING, relearned.state)
    assertEquals(0, relearned.knowStreak)
}

private fun planner_prioritizes_due_cards_then_easy_new_cards() {
    val planner = SessionPlanner(DeterministicRandom())
    val dueLate = sign("due-late")
    val dueEarly = sign("due-early")
    val easyNew = sign("easy-new")
    val mediumNew = sign("medium-new", Difficulty.MEDIUM)
    val plan = planner.planBaseSignIds(
        signs = listOf(dueLate, dueEarly, easyNew, mediumNew),
        progress = mapOf(
            dueLate.id to CardProgress(LearningState.REVIEW, 1, now.minus(1, ChronoUnit.HOURS)),
            dueEarly.id to CardProgress(LearningState.REVIEW, 1, now.minus(2, ChronoUnit.HOURS)),
        ),
        now = now,
        limit = 3,
    )
    assertEquals(listOf(dueEarly.id, dueLate.id, easyNew.id), plan)
}

private fun repeat_is_placed_after_three_other_cards_once() {
    val target = SignId("target")
    val queue = listOf(target, SignId("a"), SignId("b"), SignId("c"), SignId("d"))
        .mapIndexed { index, id -> Exposure(ExposureId("base-$index"), id) }
    val scheduled = RepeatScheduler.scheduleAfterThreeOthers(queue, 0, target, ExposureId("repeat-1"))
    assertEquals(target, scheduled[4].signId)
    assertTrue(scheduled[4].isRepeat)
    val rescheduled = RepeatScheduler.scheduleAfterThreeOthers(scheduled, 0, target, ExposureId("repeat-2"))
    assertEquals(scheduled, rescheduled, "A sign must not get a second in-session repeat.")
    val session = LearningSession(SessionId("repeat-session"), null, queue.map { it.signId }, queue, startedAt = now)
    assertEquals(scheduled, session.advance(scheduled, now).queue)
}

private fun commit_is_idempotent_and_rejects_stale_exposure() {
    val repository = InMemoryLearningRepository()
    val clock = FixedClock(now)
    val identifiers = SequentialIdentifiers()
    val root = LearningCompositionRoot(
        repository = repository,
        content = FixtureContent(listOf(sign("one"), sign("two"), sign("three"), sign("four"))),
        clock = clock,
        identifiers = identifiers,
        random = DeterministicRandom(),
    )
    val session = root.startSession.execute(SignCategory.FOOD_AND_CAFES, limit = 4)
    val exposure = checkNotNull(session.currentExposure())
    val command = arrayOf(EventId("event-1"), session.id, exposure.id, exposure.signId, ReviewChoice.LEARN)
    val committed = root.commitReview.execute(command[0] as EventId, command[1] as com.barabara.core.model.SessionId, command[2] as ExposureId, command[3] as SignId, command[4] as ReviewChoice)
    assertTrue(committed is CommitReviewResult.Committed)
    assertEquals(1, repository.eventCount())
    val repeated = root.commitReview.execute(command[0] as EventId, command[1] as com.barabara.core.model.SessionId, command[2] as ExposureId, command[3] as SignId, command[4] as ReviewChoice)
    assertTrue(repeated is CommitReviewResult.AlreadyCommitted)
    assertEquals(1, repository.eventCount())
    val stale = root.commitReview.execute(EventId("event-2"), session.id, exposure.id, exposure.signId, ReviewChoice.KNOW)
    assertEquals(CommitReviewResult.StaleExposure, stale)
    assertEquals(LearningState.LEARNING, repository.progress(exposure.signId).state)
}

private fun empty_catalog_creates_a_completed_session() {
    val root = LearningCompositionRoot(
        repository = InMemoryLearningRepository(),
        content = FixtureContent(emptyList()),
        clock = FixedClock(now),
        identifiers = SequentialIdentifiers(),
        random = DeterministicRandom(),
    )

    val session = root.startSession.execute(SignCategory.FOOD_AND_CAFES)

    assertEquals(SessionStatus.COMPLETED, session.status)
    assertEquals(emptyList<SignId>(), session.baseSignIds)
    assertEquals(now, session.completedAt)
    assertEquals(null, session.currentExposure())
}

private fun starting_again_reuses_the_active_session() {
    val root = LearningCompositionRoot(
        repository = InMemoryLearningRepository(),
        content = FixtureContent(listOf(sign("one"), sign("two"))),
        clock = FixedClock(now),
        identifiers = SequentialIdentifiers(),
        random = DeterministicRandom(),
    )

    val first = root.startSession.execute(SignCategory.FOOD_AND_CAFES, limit = 2)
    val second = root.startSession.execute(category = null, limit = 1)

    assertEquals(first.id, second.id)
    assertEquals(first.queue, second.queue)
}

private fun active_session_can_be_loaded_without_creating_a_new_one() {
    val repository = InMemoryLearningRepository()
    val root = LearningCompositionRoot(
        repository = repository,
        content = FixtureContent(listOf(sign("one"), sign("two"))),
        clock = FixedClock(now),
        identifiers = SequentialIdentifiers(),
        random = DeterministicRandom(),
    )
    val started = root.startSession.execute(SignCategory.FOOD_AND_CAFES, limit = 2)

    val loaded = LoadActiveSessionUseCase(repository).execute()

    assertEquals(started, loaded)
}

private fun planner_rejects_an_invalid_session_limit_before_mutating_state() {
    val planner = SessionPlanner(DeterministicRandom())
    val error = runCatching {
        planner.planBaseSignIds(listOf(sign("one")), emptyMap(), now, limit = 0)
    }.exceptionOrNull()

    assertTrue(error is IllegalArgumentException)
}

private fun demo_repository_rolls_back_an_interrupted_transaction() {
    val repository = DemoLearningRepository()
    val session = LearningSession(
        id = SessionId("session-to-rollback"),
        category = null,
        baseSignIds = listOf(SignId("one")),
        queue = listOf(Exposure(ExposureId("exposure-one"), SignId("one"))),
        startedAt = now,
    )

    val error = runCatching {
        repository.inTransaction {
            saveSession(session)
            error("simulate a persistence failure")
        }
    }.exceptionOrNull()

    assertTrue(error is IllegalStateException)
    assertEquals(null, repository.inTransaction { this.session(session.id) })
}

private fun bundled_catalog_contains_exactly_one_hundred_localized_cards() {
    val catalog = BundledSignContentAdapter()
    val cards = catalog.cards()

    assertEquals(100, cards.size)
    assertEquals(100, cards.map { it.sign.id }.distinct().size)
    assertEquals(SignCategory.entries.toSet(), cards.map { it.sign.category }.toSet())
    assertEquals(
        mapOf(
            SignCategory.FOOD_AND_CAFES to 20,
            SignCategory.SHOPPING to 15,
            SignCategory.GETTING_AROUND to 20,
            SignCategory.SERVICES to 15,
            SignCategory.FACILITIES to 15,
            SignCategory.OPENING_AND_NOTICES to 15,
        ),
        cards.groupingBy { it.sign.category }.eachCount(),
    )
    cards.forEach { card ->
        assertEquals(null, card.imageAssetName)
        assertEquals(null, card.sign.targetRegion)
        assertTrue(card.pronunciation.isNotBlank())
        assertTrue(card.englishMeaning.isNotBlank())
        assertTrue(card.japaneseMeaning.isNotBlank())
    }
}

private fun bundled_catalog_resolves_the_same_card_used_by_learning_sessions() {
    val catalog = BundledSignContentAdapter()
    val expected = catalog.cards().first { it.sign.targetTextKo == "김밥" }

    assertEquals(expected, catalog.cardFor(expected.sign.id))
    assertEquals(null, catalog.cardFor(SignId("does-not-exist")))
    assertEquals(expected.sign, catalog.availableSigns(null).first { it.id == expected.sign.id })
}

private fun swipe_interpreter_requires_a_quarter_width_and_maps_directions() {
    val interpreter = SwipeGestureInterpreter()

    assertEquals(null, interpreter.choiceFor(dragFraction = 0.249))
    assertEquals(ReviewChoice.KNOW, interpreter.choiceFor(dragFraction = 0.25))
    assertEquals(ReviewChoice.LEARN, interpreter.choiceFor(dragFraction = -0.25))
    assertEquals(null, interpreter.choiceFor(dragFraction = 0.0))
}

private fun collection_classifier_is_deterministic_and_uses_other_as_safe_fallback() {
    val classifier = SignCategoryClassifier()

    assertEquals(CapturedSignCategory.CAFE, classifier.classify("스타벅스 커피"))
    assertEquals(CapturedSignCategory.RESTAURANT, classifier.classify("맛있는 김밥집"))
    assertEquals(CapturedSignCategory.MART, classifier.classify("GS25 편의점"))
    assertEquals(CapturedSignCategory.BEAUTY, classifier.classify("우리 동네 미용실"))
    assertEquals(CapturedSignCategory.ENTERTAINMENT, classifier.classify("코인노래연습장"))
    assertEquals(CapturedSignCategory.OTHER, classifier.classify("culture center"))
    assertEquals(CapturedSignCategory.OTHER, classifier.classify("알 수 없는 간판"))
    for (word in listOf("약속", "지역", "무역", "수집", "편집", "CULTURE")) {
        assertEquals(CapturedSignCategory.OTHER, classifier.classify(word), word)
    }
    assertEquals(CapturedSignCategory.TRANSPORT, classifier.classify("홍대입구역"))
    assertEquals(CapturedSignCategory.ENTERTAINMENT, classifier.classify("PC방"))
    assertEquals(CapturedSignCategory.MART, classifier.classify("ＧＳ２５"))
}

private fun tier_calculator_observes_all_boundaries_and_never_exceeds_one_hundred_percent() {
    val calculator = TierCalculator()

    val boundaries = listOf(
        0 to CollectionTier.BRONZE, 9 to CollectionTier.BRONZE,
        10 to CollectionTier.SILVER, 24 to CollectionTier.SILVER,
        25 to CollectionTier.GOLD, 44 to CollectionTier.GOLD,
        45 to CollectionTier.PLATINUM, 69 to CollectionTier.PLATINUM,
        70 to CollectionTier.DIAMOND, 100 to CollectionTier.DIAMOND,
    )
    boundaries.forEach { (count, tier) -> assertEquals(tier, calculator.calculate(count).tier) }
    val diamond = calculator.calculate(70, previousTotalCaptures = 69)
    assertEquals(null, diamond.nextTierAt)
    assertEquals(100, diamond.progressPercent)
    assertTrue(diamond.isPromotion)
    assertEquals(25, calculator.calculate(30).progressPercent)
    assertEquals(false, calculator.calculate(69, previousTotalCaptures = 70).isPromotion)
    assertEquals(false, calculator.calculate(70).isPromotion)
}

private fun saved_pocket_toggle_is_idempotent_and_profile_resolves_to_supported_locale() {
    val entries = linkedMapOf<SignId, SavedPocketEntry>()
    val pocket = object : SavedPocketPort {
        override fun contains(signId: SignId) = signId in entries
        override fun save(entry: SavedPocketEntry) { entries[entry.signId] = entry }
        override fun remove(signId: SignId) { entries.remove(signId) }
        override fun entries() = entries.values.toList()
    }
    val profiles = object : LearnerProfilePort {
        var profile = LearnerProfile()
        override fun load() = profile
        override fun save(profile: LearnerProfile) { this.profile = profile }
    }

    val toggle = ToggleSavedPocketUseCase(pocket, FixedClock(now))
    assertTrue(toggle.execute(SignId("gimbap")))
    assertEquals(1, pocket.entries().size)
    assertEquals(listOf(SignId("gimbap")), LoadSavedPocketUseCase(pocket).execute().map { it.signId })
    assertEquals(false, toggle.execute(SignId("gimbap")))
    assertEquals(emptyList<SavedPocketEntry>(), pocket.entries())
    val updated = UpdateLearnerProfileUseCase(profiles).execute(" Mina ", "content://avatar", "ja-JP")
    assertEquals("Mina", updated.nickname)
    assertEquals("ja", updated.interfaceLocale.value)
    assertEquals(updated, LoadLearnerProfileUseCase(profiles).execute())
}

private fun learning_stats_counts_mastered_and_due_cards() {
    val repository = InMemoryLearningRepository()
    repository.seedProgress(SignId("mastered"), CardProgress(LearningState.REVIEW, 4, now.minus(1, ChronoUnit.HOURS), now))
    repository.seedProgress(SignId("learning"), CardProgress(LearningState.LEARNING, 0, now.plus(1, ChronoUnit.DAYS), now))

    val stats = LearningStatsUseCase(repository, FixedClock(now)).execute()

    assertEquals(2, stats.learnedCount)
    assertEquals(1, stats.masteredCount)
    assertEquals(1, stats.dueCount)
}

private fun quiz_engine_creates_selectable_answers_and_retains_only_wrong_cards_for_retry() {
    val cards = BundledSignContentAdapter().cards()
    val engine = QuizEngine()
    val questions = cards.take(3).map { engine.questionFor(it, cards) }
    questions.forEach { question ->
        assertTrue(question.choices.size == 3)
        assertTrue(question.correctAnswer in question.choices)
        assertTrue(question.hint.isNotBlank())
    }
    val answers = mapOf(
        questions[0].signId to questions[0].correctAnswer,
        questions[1].signId to "intentionally wrong",
        questions[2].signId to questions[2].correctAnswer,
    )
    val result = engine.result(answers, questions)
    assertEquals(3, result.total)
    assertEquals(2, result.correct)
    assertEquals(listOf(questions[1].signId), result.incorrectSignIds)
    val japanese = engine.questionFor(cards[0], cards, LocaleTag.japanese(), QuizMode.MATCH)
    assertEquals(cards[0].japaneseContext, japanese.prompt)
    assertEquals(cards[0].sign.targetTextKo, japanese.correctAnswer)
    assertTrue(japanese.correctAnswer in japanese.choices)
}

private fun capture_use_case_recognizes_classifies_persists_and_updates_tier_in_one_flow() {
    val records = mutableListOf<CapturedSign>()
    val store = object : CapturedSignPort {
        override fun save(imageUri: String, koreanText: String, category: CapturedSignCategory, capturedAt: Instant, targetRegion: TargetRegion?): SavedCapture {
            val sign = CapturedSign("capture-${records.size + 1}", imageUri, koreanText, category, capturedAt, targetRegion).also(records::add)
            return SavedCapture(sign, records.size)
        }
    }
    val recognizer = object : KoreanTextRecognitionPort {
        override fun recognize(imageUri: String) = RecognizedSignText("동네 약국", TargetRegion(.1, .2, .8, .5))
    }
    val result = CaptureSignUseCase(
        textRecognition = recognizer,
        capturedSigns = store,
        classifier = SignCategoryClassifier(),
        tierCalculator = TierCalculator(),
        clock = FixedClock(now),
    ).execute("content://captured-sign")

    assertEquals(CapturedSignCategory.PHARMACY, result.capturedSign.category)
    assertEquals(TargetRegion(.1, .2, .8, .5), result.capturedSign.targetRegion)
    assertEquals(1, records.size)
    assertEquals(CollectionTier.BRONZE, result.tierProgress.tier)
    assertEquals(false, result.tierProgress.isPromotion)
}

private fun captured_sign_collection_returns_latest_capture_first() {
    val older = CapturedSign("one", "content://one", "약국", CapturedSignCategory.PHARMACY, now.minus(1, ChronoUnit.HOURS))
    val newer = CapturedSign("two", "content://two", "카페", CapturedSignCategory.CAFE, now)
    val collection = object : CapturedSignCollectionPort {
        override fun capturedSigns(): List<CapturedSign> = listOf(newer, older)
    }

    assertEquals(listOf(newer, older), LoadCapturedSignCollectionUseCase(collection).execute())
}

private fun domain_sources_do_not_depend_on_android_frameworks() {
    val sourceRoot = System.getProperty("phase1.sourceRoot") ?: error("source root was not provided")
    val forbidden = listOf("import android.", "import androidx.", "import dagger.", "import androidx.compose")
    java.io.File(sourceRoot).walkTopDown().filter { it.extension == "kt" }.forEach { file ->
        val contents = file.readText()
        forbidden.forEach { importName ->
            check(importName !in contents) { "Domain/application source ${file.name} depends on $importName" }
        }
    }
}

fun main() {
    val cases = listOf(
        "locale_resolves_supported_languages_without_machine_translation" to ::locale_resolves_supported_languages_without_machine_translation,
        "review_policy_uses_one_three_seven_fourteen_day_intervals" to ::review_policy_uses_one_three_seven_fourteen_day_intervals,
        "planner_prioritizes_due_cards_then_easy_new_cards" to ::planner_prioritizes_due_cards_then_easy_new_cards,
        "repeat_is_placed_after_three_other_cards_once" to ::repeat_is_placed_after_three_other_cards_once,
        "commit_is_idempotent_and_rejects_stale_exposure" to ::commit_is_idempotent_and_rejects_stale_exposure,
        "empty_catalog_creates_a_completed_session" to ::empty_catalog_creates_a_completed_session,
        "starting_again_reuses_the_active_session" to ::starting_again_reuses_the_active_session,
        "active_session_can_be_loaded_without_creating_a_new_one" to ::active_session_can_be_loaded_without_creating_a_new_one,
        "planner_rejects_an_invalid_session_limit_before_mutating_state" to ::planner_rejects_an_invalid_session_limit_before_mutating_state,
        "demo_repository_rolls_back_an_interrupted_transaction" to ::demo_repository_rolls_back_an_interrupted_transaction,
        "bundled_catalog_contains_exactly_one_hundred_localized_cards" to ::bundled_catalog_contains_exactly_one_hundred_localized_cards,
        "bundled_catalog_resolves_the_same_card_used_by_learning_sessions" to ::bundled_catalog_resolves_the_same_card_used_by_learning_sessions,
        "swipe_interpreter_requires_a_quarter_width_and_maps_directions" to ::swipe_interpreter_requires_a_quarter_width_and_maps_directions,
        "collection_classifier_is_deterministic_and_uses_other_as_safe_fallback" to ::collection_classifier_is_deterministic_and_uses_other_as_safe_fallback,
        "tier_calculator_observes_all_boundaries_and_never_exceeds_one_hundred_percent" to ::tier_calculator_observes_all_boundaries_and_never_exceeds_one_hundred_percent,
        "saved_pocket_toggle_is_idempotent_and_profile_resolves_to_supported_locale" to ::saved_pocket_toggle_is_idempotent_and_profile_resolves_to_supported_locale,
        "learning_stats_counts_mastered_and_due_cards" to ::learning_stats_counts_mastered_and_due_cards,
        "quiz_engine_creates_selectable_answers_and_retains_only_wrong_cards_for_retry" to ::quiz_engine_creates_selectable_answers_and_retains_only_wrong_cards_for_retry,
        "capture_use_case_recognizes_classifies_persists_and_updates_tier_in_one_flow" to ::capture_use_case_recognizes_classifies_persists_and_updates_tier_in_one_flow,
        "captured_sign_collection_returns_latest_capture_first" to ::captured_sign_collection_returns_latest_capture_first,
        "domain_sources_do_not_depend_on_android_frameworks" to ::domain_sources_do_not_depend_on_android_frameworks,
    )
    (cases + captureDraftTests() + photoGeometryTests() + learningFlowTests() + quizFlowTests() + profileRulesTests()).forEach { (name, test) ->
        test()
        println("PASS $name")
    }
    println("${cases.size + captureDraftTests().size + photoGeometryTests().size + learningFlowTests().size + quizFlowTests().size + profileRulesTests().size} implementation tests passed")
}
