package com.edutask.app

import android.app.Application
import com.edutask.app.data.database.EduTaskDatabase
import com.edutask.app.data.repository.CourseRepository
import com.edutask.app.data.repository.TaskRepository
import com.edutask.app.notification.NotificationHelper

class EduTaskApplication : Application() {

    val database by lazy { EduTaskDatabase.getInstance(this) }

    val taskRepository by lazy {
        TaskRepository(database.taskDao(), database.reminderDao())
    }

    val courseRepository by lazy {
        CourseRepository(database.courseDao())
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannels(this)
    }
}
