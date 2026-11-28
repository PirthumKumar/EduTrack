package com.example.edutrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutrack.data.EduRepository
import com.example.edutrack.data.SessionWithSubject
import com.example.edutrack.data.Subject
import com.example.edutrack.util.StatsCalculator
import com.example.edutrack.util.todayEpochDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HistoryState(
    val items: List<SessionWithSubject> = emptyList(),
    val subjects: List<Subject> = emptyList(),
    val subjectFilter: Long? = null,
    val fromDay: Long? = null,
    val toDay: Long? = null,
    val totalMinutes: Int = 0
) {
    val hasFilter: Boolean get() = subjectFilter != null || fromDay != null || toDay != null
}

class HistoryViewModel(repo: EduRepository) : ViewModel() {
    private val subjectFilter = MutableStateFlow<Long?>(null)
    private val fromDay = MutableStateFlow<Long?>(null)
    private val toDay = MutableStateFlow<Long?>(null)

    val state: StateFlow<HistoryState> = combine(
        repo.sessions, repo.subjects, subjectFilter, fromDay, toDay
    ) { sessions, subjects, sub, from, to ->
        val filtered = sessions.filter {
            (sub == null || it.session.subjectId == sub) &&
                (from == null || it.session.epochDay >= from) &&
                (to == null || it.session.epochDay <= to)
        }
        HistoryState(filtered, subjects, sub, from, to, filtered.sumOf { it.session.durationMinutes })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryState())

    fun setSubject(id: Long?) { subjectFilter.value = id }
    fun setFrom(day: Long?) { fromDay.value = day }
    fun setTo(day: Long?) { toDay.value = day }

    fun setThisWeek() {
        val today = todayEpochDay()
        fromDay.value = StatsCalculator.weekStart(today); toDay.value = today
    }

    fun setLast30Days() {
        val today = todayEpochDay()
        fromDay.value = today - 29; toDay.value = today
    }

    fun clearFilters() {
        subjectFilter.value = null; fromDay.value = null; toDay.value = null
    }
}
