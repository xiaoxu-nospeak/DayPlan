package com.dayplan.app.ui.screens.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.entity.Habit
import com.dayplan.app.data.entity.HabitCheckIn
import com.dayplan.app.data.entity.HabitFrequency
import com.dayplan.app.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject

data class HabitWithStatus(
    val habit: Habit,
    val isCheckedInToday: Boolean = false,
    val streak: Int = 0,
    val totalCheckIns: Int = 0,
    val todayCount: Int = 0
)

data class HabitsUiState(
    val habits: List<HabitWithStatus> = emptyList(),
    val archivedHabits: List<Habit> = emptyList(),
    val weekCompletionRates: Map<LocalDate, Float> = emptyMap(),
    val selectedDate: LocalDate = LocalDate.now(),
    val isLoading: Boolean = true
)

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val habitRepository: HabitRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _isLoading = MutableStateFlow(true)
    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    private val _archivedHabits = MutableStateFlow<List<Habit>>(emptyList())
    private val _checkIns = MutableStateFlow<Map<Long, Boolean>>(emptyMap())
    private val _streaks = MutableStateFlow<Map<Long, Int>>(emptyMap())
    private val _todayCounts = MutableStateFlow<Map<Long, Int>>(emptyMap())
    private val _weekCompletionRates = MutableStateFlow<Map<LocalDate, Float>>(emptyMap())

    private val statusJobs = mutableMapOf<Long, kotlinx.coroutines.Job>()

    init {
        viewModelScope.launch {
            habitRepository.getActiveHabits().collect { habits ->
                _habits.value = habits
                _isLoading.value = false
                // Cancel stale collectors for habits no longer active
                val activeIds = habits.map { it.id }.toSet()
                statusJobs.keys.filter { it !in activeIds }.forEach { id ->
                    statusJobs.remove(id)?.cancel()
                }
                // Only launch new collectors for habits not yet tracked
                habits.forEach { habit ->
                    if (statusJobs[habit.id]?.isActive != true) {
                        statusJobs[habit.id] = loadHabitStatus(habit)
                    }
                }
                loadWeekCompletionRates()
            }
        }
        viewModelScope.launch {
            habitRepository.getArchivedHabits().collect { archived ->
                _archivedHabits.value = archived
            }
        }
    }

    private fun loadHabitStatus(habit: Habit): kotlinx.coroutines.Job {
        return viewModelScope.launch {
            val today = _selectedDate.value
            val startOfWeek = today.minusDays(7)
            habitRepository.getHabitCheckInsInRange(habit.id, startOfWeek, today).collect { checkIns ->
                val isCheckedToday = checkIns.any { it.checkInDate == today }
                val streak = calculateStreak(checkIns, today, habit.frequency)
                val todayCount = habitRepository.getCheckInCountForDate(habit.id, today)
                _checkIns.update { it + (habit.id to isCheckedToday) }
                _streaks.update { it + (habit.id to streak) }
                _todayCounts.update { it + (habit.id to todayCount) }
            }
        }
    }

    /**
     * Calculates the completion rate for each day of the current week (Mon..Sun).
     * A day's rate = (number of active habits checked in that day) / (total active habits).
     */
    fun loadWeekCompletionRates() {
        viewModelScope.launch {
            val today = _selectedDate.value
            val startOfWeek = today.with(DayOfWeek.MONDAY)
            val endOfWeek = startOfWeek.plusDays(6)
            val habits = _habits.value
            val total = habits.size

            val rates = mutableMapOf<LocalDate, Float>()
            if (total == 0) {
                _weekCompletionRates.value = rates
                return@launch
            }

            val checkIns = habitRepository.getAllCheckInsInRange(startOfWeek, endOfWeek).first()
            val checkedByDate = checkIns
                .map { it.checkInDate }
                .filter { !it.isBefore(startOfWeek) && !it.isAfter(endOfWeek) }
                .groupingBy { it }
                .eachCount()

            for (offset in 0L..6L) {
                val date = startOfWeek.plusDays(offset)
                val checkedCount = checkedByDate[date] ?: 0
                rates[date] = (checkedCount.toFloat() / total).coerceIn(0f, 1f)
            }
            _weekCompletionRates.value = rates
        }
    }

    private fun calculateStreak(checkIns: List<HabitCheckIn>, today: LocalDate, frequency: HabitFrequency): Int {
        val dates = checkIns.map { it.checkInDate }.sortedDescending()
        if (dates.isEmpty()) return 0
        var streak = 0
        var currentDate = today
        val step = if (frequency == HabitFrequency.DAILY) 1L else 7L
        for (date in dates) {
            if (date == currentDate || date == currentDate.minusDays(step)) {
                streak++
                currentDate = date
            } else if (date.isBefore(currentDate.minusDays(step))) {
                break
            }
        }
        return streak
    }

    val uiState: StateFlow<HabitsUiState> = combine(
        _habits, _archivedHabits, _checkIns, _streaks, _todayCounts, _weekCompletionRates, _selectedDate, _isLoading
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val habits = values[0] as List<Habit>
        @Suppress("UNCHECKED_CAST")
        val archivedHabits = values[1] as List<Habit>
        @Suppress("UNCHECKED_CAST")
        val checkIns = values[2] as Map<Long, Boolean>
        @Suppress("UNCHECKED_CAST")
        val streaks = values[3] as Map<Long, Int>
        @Suppress("UNCHECKED_CAST")
        val todayCounts = values[4] as Map<Long, Int>
        @Suppress("UNCHECKED_CAST")
        val weekCompletionRates = values[5] as Map<LocalDate, Float>
        @Suppress("UNCHECKED_CAST")
        val selectedDate = values[6] as LocalDate
        @Suppress("UNCHECKED_CAST")
        val isLoading = values[7] as Boolean

        HabitsUiState(
            habits = habits.map { habit ->
                HabitWithStatus(
                    habit = habit,
                    isCheckedInToday = checkIns[habit.id] ?: false,
                    streak = streaks[habit.id] ?: 0,
                    todayCount = todayCounts[habit.id] ?: 0
                )
            },
            archivedHabits = archivedHabits,
            weekCompletionRates = weekCompletionRates,
            selectedDate = selectedDate,
            isLoading = isLoading
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HabitsUiState())

    fun toggleCheckIn(habitId: Long) {
        viewModelScope.launch {
            habitRepository.toggleHabitCheckIn(habitId, _selectedDate.value)
            loadWeekCompletionRates()
        }
    }

    fun createHabit(name: String, frequency: HabitFrequency, color: Long = 0xFF4CAF50, icon: String = "check") {
        viewModelScope.launch {
            habitRepository.insertHabit(
                Habit(name = name, frequency = frequency, color = color, icon = icon)
            )
        }
    }

    fun editHabit(habit: Habit) {
        viewModelScope.launch {
            habitRepository.updateHabit(habit)
        }
    }

    fun archiveHabit(id: Long) {
        viewModelScope.launch {
            habitRepository.archiveHabit(id)
        }
    }

    fun restoreHabit(id: Long) {
        viewModelScope.launch {
            habitRepository.restoreHabit(id)
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch {
            habitRepository.deleteHabit(id)
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }
}
