package com.example.edutrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutrack.data.EduRepository
import com.example.edutrack.data.SessionWithSubject
import com.example.edutrack.data.StudySession
import com.example.edutrack.data.Subject
import com.example.edutrack.util.DayBar
import com.example.edutrack.util.LevelInfo
import com.example.edutrack.util.StatsCalculator
import com.example.edutrack.util.dayLabel
import com.example.edutrack.util.todayEpochDay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class SubjectSummary(val subject: Subject, val weekMinutes: Int, val lastSession: StudySession?)

data class DashboardState(
    val loaded: Boolean = false,
    val hasSubjects: Boolean = false,
    val todayMinutes: Int = 0,
    val weekMinutes: Int = 0,
    val weeklyGoalMinutes: Int = 0,
    val streak: Int = 0,
    val level: LevelInfo = StatsCalculator.levelFor(0),
    val subjects: List<SubjectSummary> = emptyList(),
    val last7: List<DayBar> = emptyList()
) {
    val goalProgress: Float get() = if (weeklyGoalMinutes == 0) 0f else weekMinutes.toFloat() / weeklyGoalMinutes
}

class DashboardViewModel(private val repo: EduRepository) : ViewModel() {

    val state: StateFlow<DashboardState> =
        combine(repo.subjects, repo.sessions) { subjects, sessions -> build(subjects, sessions) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardState())

    private fun build(subjects: List<Subject>, sessions: List<SessionWithSubject>): DashboardState {
        val today = todayEpochDay()
        val weekStart = StatsCalculator.weekStart(today)
        val all = sessions.map { it.session }
        val inWeek = { s: StudySession -> s.epochDay in weekStart..(weekStart + 6) }

        val summaries = subjects.map { subject ->
            val mine = sessions.filter { it.session.subjectId == subject.id }.map { it.session }
            SubjectSummary(
                subject = subject,
                weekMinutes = mine.filter(inWeek).sumOf { it.durationMinutes },
                lastSession = mine.firstOrNull() // list is already newest-first
            )
        }.sortedByDescending { it.lastSession?.epochDay ?: Long.MIN_VALUE }

        val days = all.map { it.epochDay }.toSet()
        return DashboardState(
            loaded = true,
            hasSubjects = subjects.isNotEmpty(),
            todayMinutes = all.filter { it.epochDay == today }.sumOf { it.durationMinutes },
            weekMinutes = all.filter(inWeek).sumOf { it.durationMinutes },
            weeklyGoalMinutes = subjects.sumOf { (it.weeklyGoalHours * 60).roundToInt() },
            streak = StatsCalculator.currentStreak(days, today),
            level = StatsCalculator.levelFor(all.sumOf { StatsCalculator.sessionXp(it) }),
            subjects = summaries,
            last7 = (today - 6..today).map { d ->
                DayBar(d, dayLabel(d), all.filter { it.epochDay == d }.sumOf { it.durationMinutes }, d == today)
            }
        )
    }

    fun loadDemoData(onDone: (String) -> Unit) {
        viewModelScope.launch {
            repo.seedDemoData()
            onDone("Sample data loaded ✨")
        }
    }
}
