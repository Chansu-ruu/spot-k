package com.spotk.platform

import android.content.Context
import com.barabara.core.application.SavedPocketPort
import com.barabara.core.model.SavedPocketEntry
import com.barabara.core.model.SignId
import java.time.Instant

/** Small offline store for signs the learner wants to revisit. */
class SharedPreferencesSavedPocket(context: Context) : SavedPocketPort {
    private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    override fun contains(signId: SignId): Boolean = preferences.contains(key(signId))

    override fun save(entry: SavedPocketEntry) {
        preferences.commitChecked { putString(key(entry.signId), entry.savedAt.toString()) }
    }

    override fun remove(signId: SignId) {
        preferences.commitChecked { remove(key(signId)) }
    }

    override fun entries(): List<SavedPocketEntry> = preferences.all.mapNotNull { (entryKey, value) ->
        val signValue = entryKey.removePrefix(PREFIX).takeIf { entryKey.startsWith(PREFIX) } ?: return@mapNotNull null
        val savedAt = (value as? String)?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return@mapNotNull null
        SavedPocketEntry(SignId(signValue), savedAt)
    }

    private fun key(signId: SignId) = "$PREFIX${signId.value}"

    private companion object {
        const val PREFERENCES = "spotk-saved-pocket"
        const val PREFIX = "sign:"
    }
}
