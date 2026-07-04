package com.edutask.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.edutask.app.R
import com.edutask.app.ui.main.MainActivity

object NotificationHelper {

    const val CHANNEL_REMINDER = "edutask_reminder"
    const val CHANNEL_GENERAL = "edutask_general"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)

            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER,
                "Reminder Deadline",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pengingat deadline tugas"
                enableVibration(true)
            }

            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL,
                "Umum",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifikasi umum EduTask"
            }

            manager.createNotificationChannels(listOf(reminderChannel, generalChannel))
        }
    }

    fun showReminderNotification(
        context: Context,
        notificationId: Int,
        taskTitle: String,
        deadline: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle("⏰ Deadline Mendekat!")
            .setContentText("$taskTitle — $deadline")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Tugas \"$taskTitle\" memiliki deadline pada $deadline. Segera selesaikan!"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notificationId, notification)
    }
}
