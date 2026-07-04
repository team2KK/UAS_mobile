package com.edutask.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EventType { DEADLINE, EXAM, HOLIDAY, OTHER }

@Entity(tableName = "calendar_events")
data class CalendarEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    @ColumnInfo(name = "event_date")
    val eventDate: String,
    @ColumnInfo(name = "event_type")
    val eventType: EventType = EventType.OTHER,
    val description: String = "",
    @ColumnInfo(name = "user_id")
    val userId: Long = 1,
    @ColumnInfo(name = "created_at")
    val createdAt: String = ""
)
