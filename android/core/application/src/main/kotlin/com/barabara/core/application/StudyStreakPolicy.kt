package com.barabara.core.application

import java.time.LocalDate

data class StudyStreakResult(val current: Int, val best: Int, val today: Boolean)

object StudyStreakPolicy {
    fun calculate(dates: List<LocalDate>, today: LocalDate): StudyStreakResult {
        val days = dates.filter { !it.isAfter(today) }.distinct().sorted()
        var current = 0
        var best = 0
        var previous: LocalDate? = null
        days.forEach { date ->
            current = if (previous?.plusDays(1) == date) current + 1 else 1
            best = maxOf(best, current)
            previous = date
        }
        if (previous == null || previous.isBefore(today.minusDays(1))) current = 0
        return StudyStreakResult(current, best, today in days)
    }
}
