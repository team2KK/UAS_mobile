package com.edutask.app.ui.statistics

import androidx.lifecycle.*
import com.edutask.app.data.model.Priority
import com.edutask.app.data.model.TaskWithCourse
import com.edutask.app.data.repository.CourseRepository
import com.edutask.app.data.repository.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class StatsState(
    val total: Int = 0,
    val completed: Int = 0,
    val active: Int = 0,
    val overdue: Int = 0,
    val completionPercent: Int = 0,
    val highCount: Int = 0,
    val mediumCount: Int = 0,
    val lowCount: Int = 0,
    val courseStats: List<CourseStatItem> = emptyList()
)

data class CourseStatItem(
    val courseName: String,
    val colorHex: String,
    val total: Int,
    val completed: Int
)

class StatisticsViewModel(
    private val taskRepository: TaskRepository,
    private val courseRepository: CourseRepository
) : ViewModel() {

    private val _stats = MutableLiveData(StatsState())
    val stats: LiveData<StatsState> = _stats

    init {
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            taskRepository.getAllTasksWithCourse().collectLatest { tasks ->
                val total = tasks.size
                val completed = tasks.count { it.task.status.name == "COMPLETED" }
                val active = tasks.count { it.task.status.name != "COMPLETED" }
                val overdue = taskRepository.getOverdueCount()
                val percent = if (total > 0) (completed * 100 / total) else 0

                val highCount = tasks.count { it.task.priority == Priority.HIGH }
                val mediumCount = tasks.count { it.task.priority == Priority.MEDIUM }
                val lowCount = tasks.count { it.task.priority == Priority.LOW }

                val grouped = tasks.groupBy { it.course }
                val courseStats = grouped.mapNotNull { (course, taskList) ->
                    if (course == null) return@mapNotNull null
                    CourseStatItem(
                        courseName = course.name,
                        colorHex = course.colorHex,
                        total = taskList.size,
                        completed = taskList.count { it.task.status.name == "COMPLETED" }
                    )
                }.sortedByDescending { it.total }

                _stats.postValue(
                    StatsState(
                        total = total,
                        completed = completed,
                        active = active,
                        overdue = overdue,
                        completionPercent = percent,
                        highCount = highCount,
                        mediumCount = mediumCount,
                        lowCount = lowCount,
                        courseStats = courseStats
                    )
                )
            }
        }
    }
}

class StatisticsViewModelFactory(
    private val taskRepository: TaskRepository,
    private val courseRepository: CourseRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StatisticsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StatisticsViewModel(taskRepository, courseRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
