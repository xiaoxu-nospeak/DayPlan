package com.dayplan.app.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.dayplan.app.data.repository.TaskRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

@HiltWorker
class PomodoroWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: TaskRepository
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val KEY_TASK_ID = "taskId"
        const val KEY_DURATION = "duration"
        const val KEY_IS_BREAK = "isBreak"
        const val UNIQUE_WORK_NAME = "pomodoro_work"

        fun buildRequest(taskId: Long, durationMinutes: Int, isBreak: Boolean = false): OneTimeWorkRequest {
            val data = Data.Builder()
                .putLong(KEY_TASK_ID, taskId)
                .putInt(KEY_DURATION, durationMinutes)
                .putBoolean(KEY_IS_BREAK, isBreak)
                .build()
            return OneTimeWorkRequestBuilder<PomodoroWorker>()
                .setInputData(data)
                .setInitialDelay(durationMinutes.toLong(), TimeUnit.MINUTES)
                .build()
        }
    }

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(KEY_TASK_ID, -1L)
        val isBreak = inputData.getBoolean(KEY_IS_BREAK, false)
        var completedCount = 0

        if (taskId > 0 && !isBreak) {
            val task = repository.getTaskById(taskId).first()
            if (task != null) {
                repository.incrementPomodoroCount(taskId)
                completedCount = task.completedPomodoros + 1
            }
        }

        NotificationHelper.showPomodoroComplete(appContext, isBreak = isBreak, completedCount = completedCount, taskId = taskId)
        return Result.success()
    }
}
