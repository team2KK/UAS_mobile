package com.edutask.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["task_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "task_id", index = true)
    val taskId: Long,
    @ColumnInfo(name = "remind_at")
    val remindAt: String,
    @ColumnInfo(name = "is_sent")
    val isSent: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: String = ""
)
