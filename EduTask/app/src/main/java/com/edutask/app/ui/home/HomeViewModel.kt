package com.edutask.app.ui.home

import androidx.lifecycle.*
import com.edutask.app.data.model.TaskWithCourse
import com.edutask.app.data.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: TaskRepository) : ViewModel() {

    val todayDeadlines: StateFlow<List<TaskWithCourse>> = repository.getTodayDeadlines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTasks: StateFlow<List<TaskWithCourse>> = repository.getAllTasksWithCourse()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statsState = MutableLiveData<StatsState>()
    val statsState: LiveData<StatsState> = _statsState

    init {
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            val total = repository.getTotalCount()
            val completed = repository.getCompletedCount()
            val overdue = repository.getOverdueCount()
            _statsState.value = StatsState(total, completed, overdue)
        }
    }

    data class StatsState(
        val total: Int = 0,
        val completed: Int = 0,
        val overdue: Int = 0
    ) {
        val completionPercent: Int
            get() = if (total == 0) 0 else (completed * 100) / total
    }
}

class HomeViewModelFactory(private val repository: TaskRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
