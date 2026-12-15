package com.spotk.platform

import android.content.Context
import com.barabara.core.application.StudyStreakPolicy
import java.time.LocalDate

data class StudyStreak(val days: Int, val studiedToday: Boolean)

class StudyStreakStore(context: Context, private val db: LearningDatabase) {
    private val prefs = context.getSharedPreferences("spotk-study-streak", Context.MODE_PRIVATE)

    @Synchronized
    fun recordStudy(today: LocalDate = LocalDate.now(), sourceId: String = "day:$today"): StudyStreak {
        val sources = sources().filterNot { it.substringAfter("|") == sourceId }.toSet() + "$today|$sourceId"
        prefs.commitChecked { putStringSet(sourcesKey(), sources) }
        return load(today)
    }

    @Synchronized
    fun removeStudy(sourceId: String, today: LocalDate = LocalDate.now()): StudyStreak {
        prefs.commitChecked { putStringSet(sourcesKey(), sources().filterNot { it.substringAfter("|") == sourceId }.toSet()) }
        return load(today)
    }

    private fun sourcesKey(): String = db.learningDao().studyResetKey()?.let { "sources:$it" } ?: "sources"

    private fun sources(): Set<String> = prefs.getStringSet(sourcesKey(), emptySet())?.toSet().orEmpty()

    fun load(today: LocalDate = LocalDate.now()): StudyStreak = result(dates() + sources().mapNotNull { runCatching { LocalDate.parse(it.substringBefore("|")) }.getOrNull() }, today)

    private fun result(days: List<LocalDate>, today: LocalDate): StudyStreak =
        StudyStreakPolicy.calculate(days, today).let { StudyStreak(it.current, it.today) }

    private fun dates(): List<LocalDate> {
        if (db.learningDao().studyResetKey() != null) return emptyList()
        prefs.getStringSet("dates", null)?.let { stored ->
            return stored.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
        }
        val last = prefs.getString("last_date", null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        return if (last == null) emptyList() else (0 until prefs.getInt("days", 0).coerceIn(0, 36500)).map { last.minusDays(it.toLong()) }
    }
}
