package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateUtils {
    private const val ISO_PATTERN = "yyyy-MM-dd"

    fun todayIso(): String {
        val formatter = SimpleDateFormat(ISO_PATTERN, Locale.US)
        return formatter.format(Calendar.getInstance().time)
    }

    fun yesterdayIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val formatter = SimpleDateFormat(ISO_PATTERN, Locale.US)
        return formatter.format(cal.time)
    }

    fun addDaysToToday(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        val formatter = SimpleDateFormat(ISO_PATTERN, Locale.US)
        return formatter.format(cal.time)
    }

    fun currentWeekKey(): String {
        val cal = Calendar.getInstance(Locale.US)
        cal.firstDayOfWeek = Calendar.MONDAY
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    fun computeNextStreak(lastPracticeDate: String, currentStreak: Int, today: String): Int {
        return when {
            lastPracticeDate == today -> maxOf(currentStreak, 1)
            lastPracticeDate == yesterdayIso() -> currentStreak + 1
            else -> 1
        }
    }

    fun formatRelativeReviewDate(nextIso: String, todayIso: String = todayIso()): String {
        if (nextIso.isBlank() || nextIso <= todayIso) return "Due now"
        if (nextIso == addDaysToToday(1)) return "Tomorrow"
        return nextIso
    }

    fun nextSpacedIntervalDays(nextStage: Int): Int = when (nextStage) {
        0 -> 0
        1 -> 1
        2 -> 3
        3 -> 7
        4 -> 14
        else -> 30
    }
}
