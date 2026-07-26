package com.dayplan.app.data.dao

import androidx.room.*
import com.dayplan.app.data.entity.Habit
import com.dayplan.app.data.entity.HabitCheckIn
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun getAllHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM habits WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM habits WHERE isActive = 0 ORDER BY createdAt DESC")
    fun getArchivedHabits(): Flow<List<Habit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    @Query("UPDATE habits SET isActive = :active WHERE id = :id")
    suspend fun setHabitActive(id: Long, active: Boolean)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCheckIn(checkIn: HabitCheckIn): Long

    @Query("DELETE FROM habit_checkins WHERE habitId = :habitId AND checkInDate = :date")
    suspend fun removeCheckIn(habitId: Long, date: LocalDate)

    @Query("SELECT * FROM habit_checkins WHERE habitId = :habitId AND checkInDate = :date")
    suspend fun getCheckInForDate(habitId: Long, date: LocalDate): HabitCheckIn?

    @Query("SELECT * FROM habit_checkins WHERE habitId = :habitId AND checkInDate BETWEEN :start AND :end ORDER BY checkInDate DESC")
    fun getCheckInsInRange(habitId: Long, start: LocalDate, end: LocalDate): Flow<List<HabitCheckIn>>

    @Query("SELECT * FROM habit_checkins WHERE checkInDate BETWEEN :start AND :end ORDER BY checkInDate DESC")
    fun getAllCheckInsInRange(start: LocalDate, end: LocalDate): Flow<List<HabitCheckIn>>

    @Query("SELECT COUNT(*) FROM habit_checkins WHERE habitId = :habitId AND checkInDate = :date")
    suspend fun getCheckInCountForDate(habitId: Long, date: LocalDate): Int

    @Query("SELECT COUNT(*) FROM habit_checkins WHERE habitId = :habitId")
    fun getTotalCheckIns(habitId: Long): Flow<Int>
}
