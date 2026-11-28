package com.example.edutrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutrack.data.EduRepository
import com.example.edutrack.data.SessionWithSubject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailViewModel(private val repo: EduRepository, sessionId: Long) : ViewModel() {
    val session: StateFlow<SessionWithSubject?> =
        repo.session(sessionId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun delete(onDeleted: (String) -> Unit) {
        val current = session.value?.session ?: return
        viewModelScope.launch {
            repo.deleteSession(current)
            onDeleted("Session deleted 🗑️")
        }
    }
}
