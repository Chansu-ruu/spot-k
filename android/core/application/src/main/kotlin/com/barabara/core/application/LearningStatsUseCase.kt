package com.barabara.core.application

import com.barabara.core.model.LearningState

data class LearningStats(
    val learnedCount: Int,
    val masteredCount: Int,
    val dueCount: Int,
)

/** Read-only learning summary; the repository stays the single source of truth. */
class LearningStatsUseCase(
    private val repository: LearningRepository,
    private val clock: Clock,
) {
    fun savedSignIds() = repository.inTransaction {
        allProgress().filterValues { it.state == LearningState.LEARNING }.keys.toSet()
    }
    fun execute(): LearningStats = repository.inTransaction {
        val cards = allProgress().values
        LearningStats(
            learnedCount = cards.count { it.lastReviewedAt != null },
            masteredCount = cards.count { it.state == LearningState.REVIEW && it.knowStreak >= 3 },
            dueCount = cards.count { it.dueAt?.isAfter(clock.now()) == false },
        )
    }
}
