package com.spotk.platform

import android.content.Context
import com.barabara.core.application.LearnerProfilePort
import com.barabara.core.model.LearnerProfile
import com.barabara.core.model.LocaleTag

/** Small local adapter for settings; image bytes remain in the photo provider. */
class SharedPreferencesLearnerProfile(context: Context) : LearnerProfilePort {
    private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    override fun load(): LearnerProfile = LearnerProfile(
        nickname = normalizeName(preferences.getString(KEY_NICKNAME, null)),
        avatarUri = preferences.getString(KEY_AVATAR_URI, null),
        interfaceLocale = LocaleTag.parse(preferences.getString(KEY_LOCALE, null) ?: "en").resolvedForContent(),
    )

    override fun save(profile: LearnerProfile) {
        preferences.commitChecked {
            putString(KEY_NICKNAME, profile.nickname)
            putString(KEY_AVATAR_URI, profile.avatarUri)
            putString(KEY_LOCALE, profile.interfaceLocale.value)
        }
    }

    private fun normalizeName(raw: String?): String {
        val clean = raw.orEmpty().filterNot { it.isISOControl() }.trim()
        return String(clean.codePoints().limit(20).toArray(), 0, minOf(20, clean.codePointCount(0, clean.length))).ifEmpty { "Explorer" }
    }

    private companion object {
        const val PREFERENCES = "spotk-learner-profile"
        const val KEY_NICKNAME = "nickname"
        const val KEY_AVATAR_URI = "avatar_uri"
        const val KEY_LOCALE = "locale"
    }
}
