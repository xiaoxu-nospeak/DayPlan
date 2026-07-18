package com.dayplan.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dayplan.app.service.ReminderScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    @Inject
    lateinit var taskRepository: com.dayplan.app.data.repository.TaskRepository

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val tasks = taskRepository.getAllTasks().first()
                    tasks.filter {
                        it.dueDate != null && it.status != com.dayplan.app.data.entity.TaskStatus.COMPLETED
                    }.forEach { task ->
                        reminderScheduler.scheduleReminder(context, task)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
