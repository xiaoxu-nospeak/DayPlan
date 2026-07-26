package com.dayplan.app.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * Handles notification quick actions: complete and snooze tasks directly from notifications.
 */
@AndroidEntryPoint
class TaskActionReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "TaskActionReceiver"
        const val ACTION_COMPLETE = "com.dayplan.app.ACTION_COMPLETE_TASK"
        const val ACTION_SNOOZE = "com.dayplan.app.ACTION_SNOOZE_TASK"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val SNOOZE_DURATION_MINUTES = 30
    }

    @Inject
    lateinit var taskRepository: TaskRepository

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (taskId <= 0) return

        val pendingResult = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        scope.launch {
            try {
                when (intent.action) {
                    ACTION_COMPLETE -> {
                        taskRepository.updateTaskStatus(taskId, TaskStatus.COMPLETED, LocalDateTime.now())
                        reminderScheduler.cancelReminder(context, taskId)
                        Log.d(TAG, "Quick completed task $taskId")
                    }
                    ACTION_SNOOZE -> {
                        val snoozeTime = System.currentTimeMillis() + SNOOZE_DURATION_MINUTES * 60_000L
                        val task = taskRepository.getTaskById(taskId).first()
                        if (task != null) {
                            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                            val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
                                putExtra(ReminderReceiver.EXTRA_TASK_ID, task.id)
                                putExtra(ReminderReceiver.EXTRA_TASK_TITLE, task.title)
                                putExtra(ReminderReceiver.EXTRA_TASK_DESC, task.description)
                            }
                            val pendingIntent = PendingIntent.getBroadcast(
                                context, (taskId % Int.MAX_VALUE).toInt(), snoozeIntent,
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP, snoozeTime, pendingIntent
                            )
                            Log.d(TAG, "Snoozed task $taskId for $SNOOZE_DURATION_MINUTES minutes")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to handle action for task $taskId", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
