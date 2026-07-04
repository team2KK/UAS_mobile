package com.edutask.app.data.repository

import com.edutask.app.data.database.dao.ReminderDao
import com.edutask.app.data.database.dao.TaskDao
import com.edutask.app.data.model.Reminder
import com.edutask.app.data.model.Task
import com.edutask.app.data.model.TaskStatus
import com.edutask.app.data.model.TaskWithCourse
import com.edutask.app.util.DateUtils
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao,
    private val reminderDao: ReminderDao
) {

    fun getAllTasksWithCourse(): Flow<List<TaskWithCourse>> = taskDao.getAllTasksWithCourse()

    fun getActiveTasks(): Flow<List<TaskWithCourse>> = taskDao.getActiveTasks()

    fun getCompletedTasks(): Flow<List<TaskWithCourse>> = taskDao.getCompletedTasks()

    fun getTodayDeadlines(): Flow<List<TaskWithCourse>> = taskDao.getTodayDeadlines()

    fun searchTasks(query: String): Flow<List<TaskWithCourse>> = taskDao.searchTasks(query)

    fun getTasksForCourse(courseId: Long): Flow<List<TaskWithCourse>> = taskDao.getTasksForCourse(courseId)

    suspend fun getTaskWithCourseById(id: Long): TaskWithCourse? = taskDao.getTaskWithCourseById(id)

    suspend fun insertTask(task: Task): Long {
        val now = DateUtils.nowIso()
        return taskDao.insert(task.copy(createdAt = now, updatedAt = now))
    }

    suspend fun updateTask(task: Task) {
        taskDao.update(task.copy(updatedAt = DateUtils.nowIso()))
    }

    suspend fun deleteTask(task: Task) {
        taskDao.delete(task)
    }

    suspend fun markTaskComplete(taskId: Long) {
        taskDao.updateStatus(taskId, TaskStatus.COMPLETED, DateUtils.nowIso())
    }

    suspend fun markTaskPending(taskId: Long) {
        taskDao.updateStatus(taskId, TaskStatus.PENDING, DateUtils.nowIso())
    }

    suspend fun getTotalCount(): Int = taskDao.getTotalTaskCount()

    suspend fun getCompletedCount(): Int = taskDao.getCompletedTaskCount()

    suspend fun getOverdueCount(): Int = taskDao.getOverdueTaskCount(DateUtils.nowIso())

    suspend fun saveReminder(reminder: Reminder): Long = reminderDao.insert(reminder)

    suspend fun deleteRemindersForTask(taskId: Long) = reminderDao.deleteRemindersForTask(taskId)
}
