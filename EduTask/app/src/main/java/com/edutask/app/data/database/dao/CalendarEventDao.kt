package com.edutask.app.data.database.dao

import androidx.room.*
import com.edutask.app.data.model.CalendarEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarEventDao {

    @Query("SELECT * FROM calendar_events ORDER BY event_date ASC")
    fun getAllEvents(): Flow<List<CalendarEvent>>

    @Query("SELECT * FROM calendar_events WHERE event_date = :date ORDER BY event_type ASC")
    fun getEventsForDate(date: String): Flow<List<CalendarEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: CalendarEvent): Long

    @Update
    suspend fun update(event: CalendarEvent)

    @Delete
    suspend fun delete(event: CalendarEvent)

    @Query("SELECT DISTINCT event_date FROM calendar_events ORDER BY event_date ASC")
    suspend fun getAllEventDates(): List<String>
}
