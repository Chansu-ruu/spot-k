package com.barabara.core.model

import java.time.Instant

/** A learner-owned street-sign capture. Image bytes stay outside the domain. */
data class CapturedSign(
    val id: String,
    val imageUri: String,
    val koreanText: String,
    val category: CapturedSignCategory,
    val capturedAt: Instant,
    val targetRegion: TargetRegion? = null,
) {
    init {
        require(id.isNotBlank())
        require(imageUri.isNotBlank())
    }
}

enum class CapturedSignCategory {
    CAFE,
    RESTAURANT,
    PHARMACY,
    MART,
    BEAUTY,
    ENTERTAINMENT,
    TRANSPORT,
    OTHER,
}

enum class CollectionTier(val minimumCaptures: Int, val nextTierAt: Int?) {
    BRONZE(0, 10),
    SILVER(10, 25),
    GOLD(25, 45),
    PLATINUM(45, 70),
    DIAMOND(70, null),
}

data class TierProgress(
    val tier: CollectionTier,
    val totalCaptures: Int,
    val minimumCaptures: Int,
    val nextTierAt: Int?,
    val progressPercent: Int,
    val isPromotion: Boolean,
)

/** Deliberately compact: never exposes a scrollable list of other learners. */
data class RankSummary(
    val rank: Int,
    val participantCount: Int,
) {
    init {
        require(rank >= 1)
        require(participantCount >= rank)
    }
}
