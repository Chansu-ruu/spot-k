package com.barabara.core.model

import java.time.Instant

enum class SignCategory {
    FOOD_AND_CAFES,
    SHOPPING,
    GETTING_AROUND,
    SERVICES,
    FACILITIES,
    OPENING_AND_NOTICES,
}

enum class Difficulty { EASY, MEDIUM }

data class TargetRegion(
    val left: Double,
    val top: Double,
    val right: Double,
    val bottom: Double,
) {
    init {
        require(left in 0.0..1.0 && top in 0.0..1.0) { "Target origin must be normalized." }
        require(right in 0.0..1.0 && bottom in 0.0..1.0) { "Target end must be normalized." }
        require(right > left && bottom > top) { "TargetRegion must have positive area." }
    }
}

data class Sign(
    val id: SignId,
    val contentVersion: Int,
    val category: SignCategory,
    val difficulty: Difficulty,
    val targetTextKo: String,
    val targetRegion: TargetRegion?,
    val isActive: Boolean = true,
) {
    init {
        require(contentVersion > 0) { "Content version must be positive." }
        require(targetTextKo.isNotBlank()) { "Korean target text must not be blank." }
    }
}

enum class LearningState { NEW, LEARNING, REVIEW }
enum class ReviewChoice { LEARN, KNOW }

data class CardProgress(
    val state: LearningState = LearningState.NEW,
    val knowStreak: Int = 0,
    val dueAt: Instant? = null,
    val lastReviewedAt: Instant? = null,
) {
    init {
        require(knowStreak >= 0) { "Know streak cannot be negative." }
    }
}
