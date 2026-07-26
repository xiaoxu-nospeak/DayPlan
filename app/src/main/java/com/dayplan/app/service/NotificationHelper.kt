package com.dayplan.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.dayplan.app.MainActivity
import com.dayplan.app.R
import com.dayplan.app.data.entity.Task

object NotificationHelper {

    const val REMINDER_CHANNEL_ID = "reminder_channel"
    const val POMODORO_CHANNEL_ID = "pomodoro_channel"

    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val reminderChannel = NotificationChannel(
            REMINDER_CHANNEL_ID,
            context.getString(R.string.channel_task_reminder_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_task_reminder_desc)
            enableVibration(true)
        }
        val pomodoroChannel = NotificationChannel(
            POMODORO_CHANNEL_ID,
            context.getString(R.string.channel_pomodoro_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_pomodoro_desc)
            enableVibration(true)
        }
        manager.createNotificationChannels(listOf(reminderChannel, pomodoroChannel))
        initialized = true
    }

    fun showTaskReminder(context: Context, task: Task) {
        init(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("taskId", task.id)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, (task.id % Int.MAX_VALUE).toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Quick action: Complete
        val completeIntent = Intent(context, TaskActionReceiver::class.java).apply {
            action = TaskActionReceiver.ACTION_COMPLETE
            putExtra(TaskActionReceiver.EXTRA_TASK_ID, task.id)
        }
        val completePending = PendingIntent.getBroadcast(
            context, (task.id % Int.MAX_VALUE).toInt() + 10000, completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Quick action: Snooze
        val snoozeIntent = Intent(context, TaskActionReceiver::class.java).apply {
            action = TaskActionReceiver.ACTION_SNOOZE
            putExtra(TaskActionReceiver.EXTRA_TASK_ID, task.id)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context, (task.id % Int.MAX_VALUE).toInt() + 20000, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(context.getString(R.string.notification_task_reminder_title))
            .setContentText(task.title)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "${task.title}\n${task.description.ifBlank { context.getString(R.string.notification_task_due) }}"
            ))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                context.getString(R.string.notification_action_complete), completePending
            )
            .addAction(
                android.R.drawable.ic_popup_reminder,
                context.getString(R.string.notification_action_snooze), snoozePending
            )
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        if (androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            return
        }
        manager.notify((task.id % Int.MAX_VALUE).toInt(), notification)
    }

    fun showPomodoroComplete(context: Context, isBreak: Boolean, completedCount: Int, taskId: Long = -1L) {
        init(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("openPomodoro", true)
            if (taskId > 0) {
                putExtra("pomodoroTaskId", taskId)
            }
        }
        val notificationId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isBreak) context.getString(R.string.notification_break_over_title) else context.getString(R.string.notification_pomodoro_done_title)
        val text = if (isBreak) {
            context.getString(R.string.notification_break_over_body, completedCount)
        } else {
            context.getString(R.string.notification_focus_done_body, completedCount)
        }

        val notification = NotificationCompat.Builder(context, POMODORO_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        if (androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            return
        }
        manager.notify(notificationId, notification)
    }
}
