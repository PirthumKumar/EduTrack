package com.example.edutrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutrack.data.EduRepository
import com.example.edutrack.data.Subject
import com.example.edutrack.util.StatsCalculator
import com.example.edutrack.util.todayEpochDay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SubjectRow(val subject: Subject, val sessionCount: Int, val totalMinutes: Int, val weekMinutes: Int)
data class SubjectErrors(val name: String? = null, val goal: String? = null) {
    val any: Boolean get() = name != null || goal != null
}

class SubjectsViewModel(private val repo: EduRepository) : ViewModel() {

    val rows: StateFlow<List<SubjectRow>> = combine(repo.subjects, repo.sessions) { subjects, sessions ->
        val weekStart = StatsCalculator.weekStart(todayEpochDay())
        subjects.map { sub ->
            val mine = sessions.map { it.session }.filter { it.subjectId == sub.id }
            SubjectRow(
                sub, mine.size, mine.sumOf { it.durationMinutes },
                mine.filter { it.epochDay >= weekStart }.sumOf { it.durationMinutes }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun save(
        editing: Subject?, name: String, goalText: String, colorArgb: Int,
        onResult: (errors: SubjectErrors, message: String?) -> Unit
    ) {
        viewModelScope.launch {
            val cleanName = name.trim()
            val goal = goalText.trim().replace(',', '.').toFloatOrNull()
            val nameError = when {
                cleanName.isEmpty() -> "Name can't be empty"
                cleanName.length > 30 -> "Max 30 characters"
                repo.isSubjectNameTaken(cleanName, editing?.id ?: 0L) -> "You already have this subject"
                else -> null
            }
            val goalError = when {
                goalText.isBlank() -> "Enter a weekly goal"
                goal == null -> "Enter a valid number (e.g. 4 or 2.5)"
                goal < 0.5f -> "Minimum goal is 0.5 hours"
                goal > 100f -> "Maximum goal is 100 hours"
                else -> null
            }
            val errors = SubjectErrors(nameError, goalError)
            if (errors.any) {
                onResult(errors, null)
                return@launch
            }
            val subject = (editing ?: Subject(name = "", colorArgb = 0, weeklyGoalHours = 0f))
                .copy(name = cleanName, colorArgb = colorArgb, weeklyGoalHours = goal!!)
            repo.saveSubject(subject)
            onResult(errors, if (editing == null) "Subject “$cleanName” added ✓" else "Subject updated ✓")
        }
    }

    fun delete(subject: Subject, onDone: (String) -> Unit) {
        viewModelScope.launch {
            repo.deleteSubject(subject)
            onDone("“${subject.name}” deleted")
        }
    }
}
