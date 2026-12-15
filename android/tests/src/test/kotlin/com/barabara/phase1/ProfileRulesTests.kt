package com.barabara.phase1

import com.barabara.core.application.*
import com.barabara.core.model.*
import java.time.LocalDate

fun profileRulesTests(): List<Pair<String, () -> Unit>> = listOf(
    "profile_imports_a_gallery_photo_and_preserves_old_profile_on_copy_failure" to {
        val prefs = object : LearnerProfilePort {
            var value = LearnerProfile(nickname = "Mina", avatarUri = "owned://old")
            override fun load() = value
            override fun save(profile: LearnerProfile) { value = profile }
        }
        val files = object : ProfilePhotoPort {
            override fun importPhoto(sourceUri: String): String {
                if (sourceUri == "gallery://broken") error("unreadable")
                return "owned://new"
            }
            override fun discardImportedPhoto(uri: String) = Unit
        }
        val change = UpdateLearnerProfileUseCase(prefs, files)
        check(change.execute("Mina", "gallery://new", "en").avatarUri == "owned://new")
        check(runCatching { change.execute("Other", "gallery://broken", "ja") }.isFailure)
        check(prefs.value.nickname == "Mina" && prefs.value.avatarUri == "owned://new")
    },
    "history_groups_only_reviewed_words_and_uses_latest_review_time" to {
        val repo = com.barabara.testfixtures.InMemoryLearningRepository()
        val a = com.barabara.core.model.SignId("a")
        val b = com.barabara.core.model.SignId("b")
        repo.inTransaction {
            saveProgress(a, com.barabara.core.model.CardProgress(com.barabara.core.model.LearningState.LEARNING, lastReviewedAt = java.time.Instant.EPOCH))
            saveProgress(b, com.barabara.core.model.CardProgress())
        }
        val result = com.barabara.core.application.LoadStudyHistoryUseCase(repo).execute()
        check(result.size == 1 && result.single().signId == a)
        check(result.single().lastReviewedAt == java.time.Instant.EPOCH)
    },
    "nickname_limit_counts_codepoints_and_empty_input_uses_explorer" to {
        val store = object : LearnerProfilePort {
            var current = LearnerProfile()
            override fun load() = current
            override fun save(profile: LearnerProfile) { current = profile }
        }
        val update = UpdateLearnerProfileUseCase(store)
        check(update.execute("  ", null, "en").nickname == "Explorer")
        check(update.execute("😀".repeat(20), null, "ja").nickname.codePointCount(0, 40) == 20)
        check(runCatching { update.execute("a".repeat(21), null, "en") }.isFailure)
        check(runCatching { update.execute("a\nb", null, "en") }.isFailure)
    },
    "streak_is_zero_after_two_days_and_future_dates_do_not_count" to {
        val today = LocalDate.of(2026, 10, 31)
        val days = listOf(today.minusDays(3), today.minusDays(2), today.plusDays(1))
        val result = StudyStreakPolicy.calculate(days, today)
        check(result.current == 0 && result.best == 2)
        check(StudyStreakPolicy.calculate(days + today.minusDays(1), today).current == 3)
        check(StudyStreakPolicy.calculate(days + today + today, today).current == 1)
    },
)
