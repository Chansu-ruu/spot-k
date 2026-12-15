package com.barabara.core.application

import com.barabara.core.model.CardProgress
import com.barabara.core.model.LearningState
import com.barabara.core.model.ReviewChoice
import java.time.Duration
import java.time.Instant

class ReviewSchedulePolicy {
    fun apply(
        previous: CardProgress,
        choice: ReviewChoice,
        repeatedInCurrentSession: Boolean,
        reviewedAt: Instant,
    ): CardProgress = when (choice) {
        ReviewChoice.LEARN -> CardProgress(
            state = LearningState.LEARNING,
            knowStreak = 0,
            dueAt = reviewedAt.plus(Duration.ofDays(1)),
            lastReviewedAt = reviewedAt,
        )

        ReviewChoice.KNOW -> {
            val streak = if (repeatedInCurrentSession) previous.knowStreak else previous.knowStreak + 1
            CardProgress(
                state = LearningState.REVIEW,
                knowStreak = streak,
                dueAt = reviewedAt.plus(Duration.ofDays(intervalDays(streak).toLong())),
                lastReviewedAt = reviewedAt,
            )
        }
    }

    private fun intervalDays(streak: Int): Int = when {
        streak <= 1 -> 1
        streak == 2 -> 3
        streak == 3 -> 7
        else -> 14
    }
}
