package com.dayplan.app.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.util.DateUtils
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor() {

    companion object {
        private const val TAG = "ReminderScheduler"
    }

    fun scheduleReminder(context: Context, task: Task) {
        if (task.dueDate == null) return
        if (task.status == TaskStatus.COMPLETED || task.status == TaskStatus.CANCELLED) {
            cancelReminder(context, task.id)
            return
        }

        val alarmTime = if (task.dueTime != null) {
            task.dueTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        } else {
            DateUtils.getStartOfDay(task.dueDate) + 9 * 60 * 60 * 1000L // 9:00 AM default
        }

        if (alarmTime <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = createReminderIntent(context, task)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, alarmTime, intent
                )
                Log.d(TAG, "Scheduled exact reminder for task ${task.id} at $alarmTime")
            } else {
                // Fallback to inexact alarm when exact alarm permission is not granted
                val fallbackIntent = createReminderIntent(context, task)
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, alarmTime, fallbackIntent
                )
                Log.w(TAG, "Exact alarm not permitted; scheduled inexact fallback for task ${task.id} at $alarmTime")
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, alarmTime, intent
            )
        }
    }

    fun cancelReminder(context: Context, taskId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val requestCode = (taskId % Int.MAX_VALUE).toInt()
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        Log.d(TAG, "Cancelled reminder for task $taskId")
    }

    fun rescheduleAll(context: Context, tasks: List<Task>) {
        tasks.filter { it.dueDate != null && (it.status == TaskStatus.PENDING || it.status == TaskStatus.IN_PROGRESS) }
            .forEach { scheduleReminder(context, it) }
    }

    private fun createReminderIntent(context: Context, task: Task): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TASK_ID, task.id)
            putExtra(ReminderReceiver.EXTRA_TASK_TITLE, task.title)
            putExtra(ReminderReceiver.EXTRA_TASK_DESC, task.description)
        }
        return PendingIntent.getBroadcast(
            context, (task.id % Int.MAX_VALUE).toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
