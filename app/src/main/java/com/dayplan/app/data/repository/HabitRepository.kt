package com.dayplan.app.data.repository

import android.util.Log
import com.dayplan.app.data.dao.HabitDao
import com.dayplan.app.data.entity.Habit
import com.dayplan.app.data.entity.HabitCheckIn
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepository @Inject constructor(
    private val habitDao: HabitDao
) {
    companion object {
        private const val TAG = "HabitRepository"
    }

    fun getAllHabits(): Flow<List<Habit>> = habitDao.getAllHabits()

    fun getActiveHabits(): Flow<List<Habit>> = habitDao.getActiveHabits()

    fun getArchivedHabits(): Flow<List<Habit>> = habitDao.getArchivedHabits()

    suspend fun insertHabit(habit: Habit): Long {
        return try {
            habitDao.insertHabit(habit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to insert habit", e)
            -1L
        }
    }

    suspend fun updateHabit(habit: Habit) {
        try {
            habitDao.updateHabit(habit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update habit", e)
        }
    }

    suspend fun deleteHabit(id: Long) {
        try {
            habitDao.deleteHabit(id)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete habit", e)
        }
    }

    suspend fun archiveHabit(id: Long) {
        try {
            habitDao.setHabitActive(id, false)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to archive habit", e)
        }
    }

    suspend fun restoreHabit(id: Long) {
        try {
            habitDao.setHabitActive(id, true)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restore habit", e)
        }
    }

    suspend fun toggleHabitCheckIn(habitId: Long, date: LocalDate) {
        try {
            val existing = habitDao.getCheckInForDate(habitId, date)
            if (existing != null) {
                habitDao.removeCheckIn(habitId, date)
            } else {
                habitDao.insertCheckIn(HabitCheckIn(habitId = habitId, checkInDate = date))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to toggle habit check-in", e)
        }
    }

    fun getHabitCheckInsInRange(habitId: Long, start: LocalDate, end: LocalDate): Flow<List<HabitCheckIn>> =
        habitDao.getCheckInsInRange(habitId, start, end)

    fun getAllCheckInsInRange(start: LocalDate, end: LocalDate): Flow<List<HabitCheckIn>> =
        habitDao.getAllCheckInsInRange(start, end)

    suspend fun getCheckInCountForDate(habitId: Long, date: LocalDate): Int {
        return try {
            habitDao.getCheckInCountForDate(habitId, date)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get check-in count", e)
            0
        }
    }

    fun getTotalCheckIns(habitId: Long): Flow<Int> = habitDao.getTotalCheckIns(habitId)
}
