package com.edutask.app.util

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object DateUtils {

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id"))
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id"))
    private val dateOnlyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun nowIso(): String = isoFormat.format(Date())

    fun formatDate(isoString: String): String {
        return try {
            val date = isoFormat.parse(isoString) ?: return isoString
            dateFormat.format(date)
        } catch (e: Exception) {
            isoString
        }
    }

    fun formatDateTime(isoString: String): String {
        return try {
            val date = isoFormat.parse(isoString) ?: return isoString
            dateTimeFormat.format(date)
        } catch (e: Exception) {
            isoString
        }
    }

    fun isoToMillis(isoString: String): Long {
        return try {
            isoFormat.parse(isoString)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    fun millisToIso(millis: Long): String = isoFormat.format(Date(millis))

    fun getCountdownLabel(isoDeadline: String): String {
        val deadlineMs = isoToMillis(isoDeadline)
        val nowMs = System.currentTimeMillis()
        val diff = deadlineMs - nowMs

        return when {
            diff < 0 -> "Sudah Lewat Deadline!"
            diff < TimeUnit.HOURS.toMillis(24) -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                if (hours < 1) "Kurang dari 1 jam!" else "$hours jam lagi"
            }
            else -> {
                val days = TimeUnit.MILLISECONDS.toDays(diff)
                "$days hari lagi"
            }
        }
    }

    fun isOverdue(isoDeadline: String): Boolean {
        return isoToMillis(isoDeadline) < System.currentTimeMillis()
    }

    fun isToday(isoDeadline: String): Boolean {
        val today = dateOnlyFormat.format(Date())
        return isoDeadline.startsWith(today)
    }

    fun todayDateOnly(): String = dateOnlyFormat.format(Date())
}
