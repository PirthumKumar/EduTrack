package com.example.edutrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutrack.data.EduRepository
import com.example.edutrack.data.Subject
import com.example.edutrack.util.Achievement
import com.example.edutrack.util.DayBar
import com.example.edutrack.util.HeatCell
import com.example.edutrack.util.LevelInfo
import com.example.edutrack.util.StatsCalculator
import com.example.edutrack.util.dayLabel
import com.example.edutrack.util.todayEpochDay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.math.roundToInt

data class SubjectBar(val subject: Subject, val minutes: Int, val goalMinutes: Int)

data class StatsState(
    val totalMinutes: Int = 0,
    val totalSessions: Int = 0,
    val avgFocus: Float = 0f,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val weekBars: List<DayBar> = emptyList(),
    val subjectBars: List<SubjectBar> = emptyList(),
    val heatColumns: List<List<HeatCell>> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val level: LevelInfo = StatsCalculator.levelFor(0)
)

/** Uses the aggregate Room queries (SUM / GROUP BY) for the charts. */
class StatsViewModel(repo: EduRepository) : ViewModel() {
    private val today = todayEpochDay()
    private val weekStart = StatsCalculator.weekStart(today)

    val state: StateFlow<StatsState> = combine(
        repo.subjects,
        repo.sessions,
        repo.dailyMinutes(0L, Long.MAX_VALUE),
        repo.minutesPerSubject(weekStart, weekStart + 6)
    ) { subjects, sessions, daily, perSubject ->
        val all = sessions.map { it.session }
        val dailyMap = daily.associate { it.epochDay to it.minutes }
        val days = dailyMap.keys
        val longest = StatsCalculator.longestStreak(days)
        val subjectMap = perSubject.associate { it.subjectId to it.minutes }

        val heatStart = weekStart - 11 * 7
        StatsState(
            totalMinutes = all.sumOf { it.durationMinutes },
            totalSessions = all.size,
            avgFocus = if (all.isEmpty()) 0f else all.map { it.focusRating }.average().toFloat(),
            currentStreak = StatsCalculator.currentStreak(days, today),
            longestStreak = longest,
            weekBars = (weekStart..weekStart + 6).map { d ->
                DayBar(d, dayLabel(d), dailyMap[d] ?: 0, d == today)
            },
            subjectBars = subjects.map {
                SubjectBar(it, subjectMap[it.id] ?: 0, (it.weeklyGoalHours * 60).roundToInt())
            }.sortedByDescending { it.minutes },
            heatColumns = (0 until 12).map { w ->
                (0 until 7).map { d ->
                    val day = heatStart + w * 7 + d
                    val min = dailyMap[day] ?: 0
                    HeatCell(day, min, StatsCalculator.heatLevel(min), day > today)
                }
            },
            achievements = StatsCalculator.achievements(all, all.map { it.subjectId }.toSet().size, longest),
            level = StatsCalculator.levelFor(all.sumOf { StatsCalculator.sessionXp(it) })
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsState())
}
