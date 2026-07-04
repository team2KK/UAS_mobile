package com.edutask.app.data.model

enum class TaskStatus {
    PENDING, IN_PROGRESS, COMPLETED;

    fun label(): String = when (this) {
        PENDING -> "Belum Dikerjakan"
        IN_PROGRESS -> "Sedang Dikerjakan"
        COMPLETED -> "Selesai"
    }
}
