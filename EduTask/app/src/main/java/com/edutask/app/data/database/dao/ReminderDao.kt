package com.edutask.app.data.database.dao

import androidx.room.*
import com.edutask.app.data.model.Reminder
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminders WHERE task_id = :taskId")
    fun getRemindersForTask(taskId: Long): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE task_id = :taskId AND is_sent = 0")
    suspend fun getPendingRemindersForTask(taskId: Long): List<Reminder>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: Reminder): Long

    @Delete
    suspend fun delete(reminder: Reminder)

    @Query("DELETE FROM reminders WHERE task_id = :taskId")
    suspend fun deleteRemindersForTask(taskId: Long)

    @Query("UPDATE reminders SET is_sent = 1 WHERE id = :reminderId")
    suspend fun markAsSent(reminderId: Long)
}
