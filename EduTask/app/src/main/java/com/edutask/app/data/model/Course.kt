package com.edutask.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val code: String = "",
    val lecturer: String = "",
    @ColumnInfo(name = "color_hex")
    val colorHex: String = "#4F46E5",
    val semester: Int = 1,
    val sks: Int = 3,
    @ColumnInfo(name = "user_id")
    val userId: Long = 1,
    @ColumnInfo(name = "created_at")
    val createdAt: String = ""
)
