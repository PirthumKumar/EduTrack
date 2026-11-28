package com.example.edutrack.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutrack.data.EduRepository
import com.example.edutrack.data.StudySession
import com.example.edutrack.data.Subject
import com.example.edutrack.util.StatsCalculator
import com.example.edutrack.util.todayEpochDay
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil

data class CompletedSession(val minutes: Int, val xp: Int, val subjectName: String)

data class TimerState(
    val presetMinutes: Int = 25,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val running: Boolean = false,
    val started: Boolean = false,
    val subjectId: Long? = null,
    val completed: CompletedSession? = null
) {
    val progress: Float get() = if (totalSeconds == 0) 0f else 1f - remainingSeconds.toFloat() / totalSeconds
}

class TimerViewModel(private val repo: EduRepository) : ViewModel() {
    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    val subjects: StateFlow<List<Subject>> =
        repo.subjects.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var job: Job? = null
    private var endAt = 0L

    fun selectSubject(id: Long) = _state.update { it.copy(subjectId = id) }

    fun selectPreset(minutes: Int) {
        if (_state.value.started) return
        _state.update { it.copy(presetMinutes = minutes, totalSeconds = minutes * 60, remainingSeconds = minutes * 60) }
    }

    fun start() {
        val s = _state.value
        if (s.subjectId == null || s.running) return
        endAt = SystemClock.elapsedRealtime() + s.remainingSeconds * 1000L
        _state.update { it.copy(running = true, started = true) }
        job = viewModelScope.launch {
            while (true) {
                delay(200)
                val left = ceil((endAt - SystemClock.elapsedRealtime()) / 1000.0).toInt().coerceAtLeast(0)
                _state.update { it.copy(remainingSeconds = left) }
                if (left <= 0) {
                    saveAndReset(_state.value.totalSeconds / 60)
                    break
                }
            }
        }
    }

    fun pause() {
        job?.cancel()
        _state.update { it.copy(running = false) }
    }

    fun reset() {
        job?.cancel()
        _state.update {
            TimerState(
                presetMinutes = it.presetMinutes, totalSeconds = it.totalSeconds,
                remainingSeconds = it.totalSeconds, subjectId = it.subjectId
            )
        }
    }

    fun finishEarly(onMessage: (String) -> Unit) {
        val s = _state.value
        val minutes = (s.totalSeconds - s.remainingSeconds) / 60
        if (minutes < 1) {
            onMessage("Study at least 1 minute to save a session")
            return
        }
        job?.cancel()
        viewModelScope.launch { saveAndReset(minutes) }
    }

    fun dismissCompleted() = _state.update { it.copy(completed = null) }

    private suspend fun saveAndReset(minutes: Int) {
        val s = _state.value
        val subjectId = s.subjectId ?: return
        val session = StudySession(
            subjectId = subjectId, durationMinutes = minutes, epochDay = todayEpochDay(),
            notes = "Focus Timer session", focusRating = 4, fromTimer = true
        )
        repo.saveSession(session)
        val name = subjects.value.firstOrNull { it.id == subjectId }?.name ?: "your subject"
        _state.update {
            TimerState(
                presetMinutes = it.presetMinutes, totalSeconds = it.presetMinutes * 60,
                remainingSeconds = it.presetMinutes * 60, subjectId = subjectId,
                completed = CompletedSession(minutes, StatsCalculator.sessionXp(session), name)
            )
        }
    }

    override fun onCleared() {
        job?.cancel()
    }
}
