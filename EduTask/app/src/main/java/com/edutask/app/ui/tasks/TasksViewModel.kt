package com.edutask.app.ui.tasks

import androidx.lifecycle.*
import com.edutask.app.data.model.TaskWithCourse
import com.edutask.app.data.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val allTasks: StateFlow<List<TaskWithCourse>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) repository.getAllTasksWithCourse()
            else repository.searchTasks(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTasks: StateFlow<List<TaskWithCourse>> = repository.getActiveTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedTasks: StateFlow<List<TaskWithCourse>> = repository.getCompletedTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    suspend fun markComplete(taskId: Long) = repository.markTaskComplete(taskId)

    suspend fun markPending(taskId: Long) = repository.markTaskPending(taskId)

    suspend fun deleteTask(taskId: Long) {
        val taskWithCourse = repository.getTaskWithCourseById(taskId) ?: return
        repository.deleteTask(taskWithCourse.task)
    }
}

class TasksViewModelFactory(private val repository: TaskRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TasksViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TasksViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
