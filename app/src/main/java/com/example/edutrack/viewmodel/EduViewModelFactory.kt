package com.example.edutrack.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edutrack.EduTrackApplication
import com.example.edutrack.data.EduRepository

class EduViewModelFactory(
    private val repo: EduRepository,
    private val id: Long = -1L
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val vm: ViewModel = when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> DashboardViewModel(repo)
            modelClass.isAssignableFrom(SessionFormViewModel::class.java) -> SessionFormViewModel(repo, id)
            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> HistoryViewModel(repo)
            modelClass.isAssignableFrom(DetailViewModel::class.java) -> DetailViewModel(repo, id)
            modelClass.isAssignableFrom(SubjectsViewModel::class.java) -> SubjectsViewModel(repo)
            modelClass.isAssignableFrom(StatsViewModel::class.java) -> StatsViewModel(repo)
            modelClass.isAssignableFrom(TimerViewModel::class.java) -> TimerViewModel(repo)
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
        return vm as T
    }
}

@Composable
inline fun <reified VM : ViewModel> eduViewModel(id: Long = -1L): VM {
    val app = LocalContext.current.applicationContext as EduTrackApplication
    return viewModel(key = "${VM::class.java.simpleName}_$id", factory = EduViewModelFactory(app.repository, id))
}
