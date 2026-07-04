package com.edutask.app.data.database

import androidx.room.TypeConverter
import com.edutask.app.data.model.EventType
import com.edutask.app.data.model.Priority
import com.edutask.app.data.model.TaskStatus

class Converters {

    @TypeConverter
    fun priorityToString(priority: Priority): String = priority.name

    @TypeConverter
    fun stringToPriority(value: String): Priority = Priority.valueOf(value)

    @TypeConverter
    fun statusToString(status: TaskStatus): String = status.name

    @TypeConverter
    fun stringToStatus(value: String): TaskStatus = TaskStatus.valueOf(value)

    @TypeConverter
    fun eventTypeToString(type: EventType): String = type.name

    @TypeConverter
    fun stringToEventType(value: String): EventType = EventType.valueOf(value)
}
