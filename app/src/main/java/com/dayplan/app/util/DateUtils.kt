package com.dayplan.app.util

import android.content.Context
import com.dayplan.app.R
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object DateUtils {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    private val displayTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun formatDueDate(context: Context, date: LocalDate?): String {
        if (date == null) return ""
        val today = LocalDate.now()
        return when {
            date == today -> context.getString(R.string.date_today)
            date == today.plusDays(1) -> context.getString(R.string.date_tomorrow)
            date == today.minusDays(1) -> context.getString(R.string.date_yesterday)
            date.year == today.year -> {
                val pattern = context.getString(R.string.date_display_format)
                date.format(DateTimeFormatter.ofPattern(pattern))
            }
            else -> date.format(dateFormatter)
        }
    }

    fun formatDateTime(dateTime: LocalDateTime?): String {
        if (dateTime == null) return ""
        return dateTime.format(dateTimeFormatter)
    }

    fun formatDisplayDate(context: Context, date: LocalDate): String {
        val pattern = context.getString(R.string.date_display_format)
        return date.format(DateTimeFormatter.ofPattern(pattern))
    }

    fun formatDisplayTime(dateTime: LocalDateTime): String = dateTime.format(displayTimeFormatter)

    fun isOverdue(task: Task): Boolean {
        if (task.status == TaskStatus.COMPLETED || task.status == TaskStatus.CANCELLED) return false
        val dueDate = task.dueDate ?: return false
        return dueDate.isBefore(LocalDate.now())
    }

    fun isToday(date: LocalDate?): Boolean = date == LocalDate.now()

    fun isTomorrow(date: LocalDate?): Boolean = date == LocalDate.now().plusDays(1)

    fun getStartOfDay(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun getEndOfDay(date: LocalDate): Long =
        date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1

    fun formatDuration(millis: Long): String {
        val totalSeconds = maxOf(0L, millis / 1000)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    fun formatMinutes(context: Context, minutes: Int): String {
        if (minutes <= 0) return context.getString(R.string.duration_zero)
        val hours = minutes / 60
        val mins = minutes % 60
        return when {
            hours > 0 && mins > 0 -> context.getString(R.string.duration_hours_mins, hours, mins)
            hours > 0 -> context.getString(R.string.duration_hours_only, hours)
            else -> context.getString(R.string.duration_mins_only, mins)
        }
    }

    fun daysBetween(start: LocalDate, end: LocalDate): Long =
        ChronoUnit.DAYS.between(start, end)
}
