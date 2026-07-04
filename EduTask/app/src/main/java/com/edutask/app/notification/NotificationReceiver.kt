package com.edutask.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.*
import com.edutask.app.EduTaskApplication

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            rescheduleAllReminders(context)
        }
    }

    private fun rescheduleAllReminders(context: Context) {
        val app = context.applicationContext as? EduTaskApplication ?: return
        val workManager = WorkManager.getInstance(context)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInputData(workDataOf(
                ReminderWorker.KEY_TASK_ID to -1L,
                ReminderWorker.KEY_TASK_TITLE to "Reminder",
                ReminderWorker.KEY_DEADLINE to ""
            ))
            .build()
    }
}
