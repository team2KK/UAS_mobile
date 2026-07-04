package com.edutask.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.edutask.app.data.database.dao.*
import com.edutask.app.data.model.*

@Database(
    entities = [Course::class, Task::class, Reminder::class, CalendarEvent::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class EduTaskDatabase : RoomDatabase() {

    abstract fun courseDao(): CourseDao
    abstract fun taskDao(): TaskDao
    abstract fun reminderDao(): ReminderDao
    abstract fun calendarEventDao(): CalendarEventDao

    companion object {
        @Volatile
        private var INSTANCE: EduTaskDatabase? = null

        fun getInstance(context: Context): EduTaskDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    EduTaskDatabase::class.java,
                    "edutask.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
