package com.example.edutrack.util

import com.example.edutrack.data.StudySession
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.max
import kotlin.math.min

/** XP / level information for the gamification layer. */
data class LevelInfo(
    val level: Int,
    val title: String,
    val xp: Int,
    val xpIntoLevel: Int,
    val xpForNext: Int
) {
    val progress: Float get() = if (xpForNext == 0) 0f else xpIntoLevel.toFloat() / xpForNext
}

data class Achievement(
    val emoji: String,
    val title: String,
    val description: String,
    val progress: Float
) {
    val unlocked: Boolean get() = progress >= 1f
}

data class DayBar(val epochDay: Long, val label: String, val minutes: Int, val isToday: Boolean)
data class HeatCell(val epochDay: Long, val minutes: Int, val level: Int, val isFuture: Boolean)

/** Pure Kotlin helpers (no Android) so they are easy to unit-test. */
object StatsCalculator {
    private val titles = listOf(
        "Curious Cub", "Page Turner", "Focus Padawan", "Knowledge Knight",
        "Study Sage", "Mind Architect", "Grand Scholar", "Legend of Learning"
    )

    fun weekStart(epochDay: Long): Long =
        LocalDate.ofEpochDay(epochDay).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay()

    /** Every session earns its minutes plus a small bonus for good focus. */
    fun sessionXp(s: StudySession): Int = s.durationMinutes + s.focusRating * 2

    fun levelFor(xp: Int): LevelInfo {
        var level = 1
        var floor = 0
        var need = 100
        while (xp >= floor + need) {
            floor += need
            level++
            need = 100 + (level - 1) * 50
        }
        return LevelInfo(level, titles[min(level - 1, titles.lastIndex)], xp, xp - floor, need)
    }

    /** Consecutive study days ending today (or yesterday, so the streak survives until midnight). */
    fun currentStreak(days: Set<Long>, today: Long): Int {
        var d = if (today in days) today else today - 1
        var count = 0
        while (d in days) {
            count++
            d--
        }
        return count
    }

    fun longestStreak(days: Set<Long>): Int {
        var best = 0
        var run = 0
        var prev: Long? = null
        for (d in days.sorted()) {
            run = if (prev != null && d == prev + 1) run + 1 else 1
            best = max(best, run)
            prev = d
        }
        return best
    }
    fun heatLevel(minutes: Int): Int = when {
        minutes <= 0 -> 0
        minutes < 30 -> 1
        minutes < 60 -> 2
        minutes < 120 -> 3
        else -> 4
    }

    fun achievements(sessions: List<StudySession>, subjectsStudied: Int, longestStreak: Int): List<Achievement> {
        fun p(value: Number, target: Number) = min(1f, value.toFloat() / target.toFloat())
        val totalMinutes = sessions.sumOf { it.durationMinutes }
        return listOf(
            Achievement("🚀", "First Step", "Log your first session", p(sessions.size, 1)),
            Achievement("🔥", "On Fire", "3-day study streak", p(longestStreak, 3)),
            Achievement("⚡", "Week Warrior", "7-day study streak", p(longestStreak, 7)),
            Achievement("⏳", "Time Lord", "Study for 10 hours", p(totalMinutes, 600)),
            Achievement("🏆", "Centurion", "Study for 50 hours", p(totalMinutes, 3000)),
            Achievement("🎯", "Laser Focus", "Five sessions rated 5★", p(sessions.count { it.focusRating == 5 }, 5)),
            Achievement("🧭", "Explorer", "Study 3 different subjects", p(subjectsStudied, 3)),
            Achievement("🍅", "Timer Titan", "Complete 5 timer sessions", p(sessions.count { it.fromTimer }, 5))
        )
    }
}
