package com.barabara.core.model

import java.time.Instant

data class LearnerProfile(
    val nickname: String = "Explorer",
    val avatarUri: String? = null,
    val interfaceLocale: LocaleTag = LocaleTag.english(),
) {
    init {
        require(nickname.isNotBlank() && nickname.codePointCount(0, nickname.length) <= 20) { "Nickname must contain at most 20 characters." }
        require(nickname.none { it.isISOControl() }) { "Nickname cannot contain control characters." }
    }
}

data class SavedPocketEntry(
    val signId: SignId,
    val savedAt: Instant,
)
