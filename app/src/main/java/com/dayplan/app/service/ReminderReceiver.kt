package com.dayplan.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dayplan.app.R
import com.dayplan.app.data.entity.Task

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_TASK_ID = "task_id"
        const val EXTRA_TASK_TITLE = "task_title"
        const val EXTRA_TASK_DESC = "task_desc"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val title = intent.getStringExtra(EXTRA_TASK_TITLE) ?: context.getString(R.string.unknown_task)
        val desc = intent.getStringExtra(EXTRA_TASK_DESC) ?: ""

        val task = Task(id = taskId, title = title, description = desc)
        NotificationHelper.showTaskReminder(context, task)
    }
}
