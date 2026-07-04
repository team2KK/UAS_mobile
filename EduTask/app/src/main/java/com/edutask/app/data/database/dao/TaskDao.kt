package com.edutask.app.data.database.dao

import androidx.room.*
import com.edutask.app.data.model.Task
import com.edutask.app.data.model.TaskStatus
import com.edutask.app.data.model.TaskWithCourse
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Transaction
    @Query("SELECT * FROM tasks ORDER BY deadline ASC")
    fun getAllTasksWithCourse(): Flow<List<TaskWithCourse>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE status != 'COMPLETED' ORDER BY deadline ASC")
    fun getActiveTasks(): Flow<List<TaskWithCourse>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE status = 'COMPLETED' ORDER BY updated_at DESC")
    fun getCompletedTasks(): Flow<List<TaskWithCourse>>

    @Transaction
    @Query("""
        SELECT * FROM tasks
        WHERE date(deadline) = date('now', 'localtime')
        AND status != 'COMPLETED'
        ORDER BY deadline ASC
    """)
    fun getTodayDeadlines(): Flow<List<TaskWithCourse>>

    @Transaction
    @Query("""
        SELECT * FROM tasks
        WHERE (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')
        ORDER BY deadline ASC
    """)
    fun searchTasks(query: String): Flow<List<TaskWithCourse>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskWithCourseById(id: Long): TaskWithCourse?

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): Task?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("UPDATE tasks SET status = :status, updated_at = :updatedAt WHERE id = :taskId")
    suspend fun updateStatus(taskId: Long, status: TaskStatus, updatedAt: String)

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getTotalTaskCount(): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE status = 'COMPLETED'")
    suspend fun getCompletedTaskCount(): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE status != 'COMPLETED' AND deadline < :now")
    suspend fun getOverdueTaskCount(now: String): Int

    @Transaction
    @Query("SELECT * FROM tasks WHERE course_id = :courseId ORDER BY deadline ASC")
    fun getTasksForCourse(courseId: Long): Flow<List<TaskWithCourse>>
}
