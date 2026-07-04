package com.edutask.app.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ReminderWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(KEY_TASK_ID, -1L)
        val taskTitle = inputData.getString(KEY_TASK_TITLE) ?: return Result.failure()
        val deadline = inputData.getString(KEY_DEADLINE) ?: return Result.failure()

        NotificationHelper.showReminderNotification(
            context = context,
            notificationId = taskId.toInt(),
            taskTitle = taskTitle,
            deadline = deadline
        )

        return Result.success()
    }

    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_TASK_TITLE = "task_title"
        const val KEY_DEADLINE = "deadline"
        const val WORK_TAG_PREFIX = "reminder_"
    }
}
