package com.example.edutrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutrack.data.EduRepository
import com.example.edutrack.data.StudySession
import com.example.edutrack.data.Subject
import com.example.edutrack.util.todayEpochDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionFormState(
    val isEdit: Boolean = false,
    val subjectId: Long? = null,
    val duration: String = "",
    val epochDay: Long = todayEpochDay(),
    val notes: String = "",
    val rating: Int = 3,
    val subjectError: String? = null,
    val durationError: String? = null,
    val dateError: String? = null,
    val notesError: String? = null
)

/** Holds the form state (state hoisting) and validates every field before saving. */
class SessionFormViewModel(
    private val repo: EduRepository,
    private val sessionId: Long
) : ViewModel() {

    private val _state = MutableStateFlow(SessionFormState(isEdit = sessionId > 0))
    val state: StateFlow<SessionFormState> = _state.asStateFlow()

    val subjects: StateFlow<List<Subject>> =
        repo.subjects.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var original: StudySession? = null

    init {
        if (sessionId > 0) {
            viewModelScope.launch {
                repo.getSession(sessionId)?.let { s ->
                    original = s
                    _state.update {
                        it.copy(
                            subjectId = s.subjectId, duration = s.durationMinutes.toString(),
                            epochDay = s.epochDay, notes = s.notes, rating = s.focusRating
                        )
                    }
                }
            }
        }
    }

    fun onSubject(id: Long) = _state.update { it.copy(subjectId = id, subjectError = null) }
    fun onDuration(text: String) = _state.update { it.copy(duration = text.take(4), durationError = null) }
    fun onQuickDuration(minutes: Int) = _state.update { it.copy(duration = minutes.toString(), durationError = null) }
    fun onDate(day: Long) = _state.update { it.copy(epochDay = day, dateError = null) }
    fun onNotes(text: String) = _state.update { it.copy(notes = text.take(501), notesError = null) }
    fun onRating(r: Int) = _state.update { it.copy(rating = r) }
    private fun validate(): Boolean {
        val s = _state.value
        val minutes = s.duration.trim().toIntOrNull()
        val subjectError = if (s.subjectId == null) "Please choose a subject" else null
        val durationError = when {
            s.duration.isBlank() -> "Duration can't be empty"
            minutes == null -> "Enter a whole number of minutes"
            minutes < 1 -> "Must be at least 1 minute"
            minutes > 1440 -> "A day only has 1440 minutes 😉"
            else -> null
        }
        val dateError = if (s.epochDay > todayEpochDay()) "Date can't be in the future" else null
        val notesError = if (s.notes.length > 500) "Notes are limited to 500 characters" else null
        _state.update {
            it.copy(subjectError = subjectError, durationError = durationError, dateError = dateError, notesError = notesError)
        }
        return listOf(subjectError, durationError, dateError, notesError).all { it == null }
    }

    fun save(onSaved: (String) -> Unit) {
        if (!validate()) return
        val s = _state.value
        viewModelScope.launch {
            val session = (original ?: StudySession(subjectId = 0, durationMinutes = 0, epochDay = 0)).copy(
                subjectId = s.subjectId!!,
                durationMinutes = s.duration.trim().toInt(),
                epochDay = s.epochDay,
                notes = s.notes.trim(),
                focusRating = s.rating
            )
            repo.saveSession(session)
            onSaved(if (s.isEdit) "Session updated ✓" else "Session logged — nice work! 🎉")
        }
    }
}
