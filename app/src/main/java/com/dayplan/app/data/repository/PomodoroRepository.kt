package com.dayplan.app.data.repository

import android.util.Log
import com.dayplan.app.data.dao.PomodoroDao
import com.dayplan.app.data.entity.PomodoroSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PomodoroRepository @Inject constructor(
    private val pomodoroDao: PomodoroDao
) {
    companion object {
        private const val TAG = "PomodoroRepository"
        private const val DATE_REFRESH_INTERVAL_MS = 60_000L
    }

    fun getSessionsForTask(taskId: Long): Flow<List<PomodoroSession>> =
        pomodoroDao.getSessionsForTask(taskId)

    suspend fun insertSession(session: PomodoroSession): Long {
        return try {
            pomodoroDao.insertSession(session)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to insert pomodoro session", e)
            -1L
        }
    }

    fun getSessionCountForToday(): Flow<Int> = flow {
        while (true) {
            val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            emit(pomodoroDao.getSessionCountForToday(startOfDay).first())
            delay(DATE_REFRESH_INTERVAL_MS)
        }
    }

    fun getTotalFocusTimeForToday(): Flow<Long> = flow {
        while (true) {
            val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            emit(pomodoroDao.getTotalFocusTimeForToday(startOfDay).first())
            delay(DATE_REFRESH_INTERVAL_MS)
        }
    }

    fun getSessionsInDateRange(start: Long, end: Long): Flow<List<PomodoroSession>> =
        pomodoroDao.getSessionsInDateRange(start, end)
}
