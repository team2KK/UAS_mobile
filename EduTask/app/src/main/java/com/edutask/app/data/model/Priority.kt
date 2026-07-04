package com.edutask.app.data.model

enum class Priority {
    HIGH, MEDIUM, LOW;

    fun label(): String = when (this) {
        HIGH -> "Tinggi"
        MEDIUM -> "Sedang"
        LOW -> "Rendah"
    }

    fun emoji(): String = when (this) {
        HIGH -> "🔴"
        MEDIUM -> "🟡"
        LOW -> "🟢"
    }
}
