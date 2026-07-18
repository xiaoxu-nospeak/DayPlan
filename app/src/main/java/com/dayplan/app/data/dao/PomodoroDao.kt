package com.dayplan.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dayplan.app.data.entity.PomodoroSession
import kotlinx.coroutines.flow.Flow

@Dao
interface PomodoroDao {

    @Query("SELECT * FROM pomodoro_sessions WHERE taskId = :taskId ORDER BY startTime DESC")
    fun getSessionsForTask(taskId: Long): Flow<List<PomodoroSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PomodoroSession): Long

    @Query("SELECT COUNT(*) FROM pomodoro_sessions WHERE startTime >= :startOfDay AND wasCompleted = 1")
    fun getSessionCountForToday(startOfDay: Long): Flow<Int>

    @Query("SELECT COALESCE(SUM(duration), 0) FROM pomodoro_sessions WHERE startTime >= :startOfDay AND wasCompleted = 1")
    fun getTotalFocusTimeForToday(startOfDay: Long): Flow<Long>

    @Query("SELECT * FROM pomodoro_sessions WHERE startTime BETWEEN :start AND :end ORDER BY startTime DESC")
    fun getSessionsInDateRange(start: Long, end: Long): Flow<List<PomodoroSession>>
}
