package com.dayplan.app.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.data.repository.PomodoroRepository
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class StatsPeriod {
    WEEK, MONTH, ALL
}

data class DateCount(val date: LocalDate, val count: Int)

data class PomodoroStats(
    val totalSessions: Int = 0,
    val totalFocusMinutes: Int = 0,
    val todaySessions: Int = 0,
    val todayFocusMinutes: Int = 0
)

data class StatsUiState(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val previousPeriodCompleted: Int = 0,
    val completionRate: Float = 0f,
    val tasksByPriority: Map<Priority, Int> = emptyMap(),
    val weeklyCompletion: List<DateCount> = emptyList(),
    val pomodoroStats: PomodoroStats = PomodoroStats(),
    val dailyPomodoros: List<DateCount> = emptyList(),
    val streakDays: Int = 0,
    val selectedPeriod: StatsPeriod = StatsPeriod.WEEK,
    val isLoading: Boolean = true
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val pomodoroRepository: PomodoroRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadStats()
    }

    fun loadStats() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val allTasks = taskRepository.getAllTasks().first()
            val period = _uiState.value.selectedPeriod

            val filteredTasks = when (period) {
                StatsPeriod.WEEK -> {
                    val weekAgo = LocalDate.now().minusDays(7)
                    allTasks.filter { task ->
                        task.createdAt.toLocalDate().isAfter(weekAgo) ||
                            task.completedAt?.toLocalDate()?.isAfter(weekAgo) == true
                    }
                }
                StatsPeriod.MONTH -> {
                    val monthAgo = LocalDate.now().minusMonths(1)
                    allTasks.filter { task ->
                        task.createdAt.toLocalDate().isAfter(monthAgo) ||
                            task.completedAt?.toLocalDate()?.isAfter(monthAgo) == true
                    }
                }
                StatsPeriod.ALL -> allTasks
            }

            val totalTasks = filteredTasks.size
            val completedTasks = filteredTasks.count { it.status == TaskStatus.COMPLETED }
            val completionRate = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f

            // Compute previous period completions for week-over-week comparison
            val previousPeriodCompleted = when (period) {
                StatsPeriod.WEEK -> {
                    val prevStart = LocalDate.now().minusDays(14)
                    val prevEnd = LocalDate.now().minusDays(7)
                    allTasks.count { task ->
                        val d = task.completedAt?.toLocalDate()
                        d != null && !d.isBefore(prevStart) && d.isBefore(prevEnd)
                    }
                }
                StatsPeriod.MONTH -> {
                    val prevStart = LocalDate.now().minusMonths(2)
                    val prevEnd = LocalDate.now().minusMonths(1)
                    allTasks.count { task ->
                        val d = task.completedAt?.toLocalDate()
                        d != null && !d.isBefore(prevStart) && d.isBefore(prevEnd)
                    }
                }
                StatsPeriod.ALL -> 0
            }

            val tasksByPriority = Priority.entries.associateWith { priority ->
                filteredTasks.count { it.priority == priority }
            }

            val weeklyCompletion = buildWeeklyCompletion(allTasks)
            val pomodoroStats = buildPomodoroStats()
            val dailyPomodoros = buildDailyPomodoros()
            val streakDays = calculateStreak(allTasks)

            _uiState.update {
                it.copy(
                    totalTasks = totalTasks,
                    completedTasks = completedTasks,
                    previousPeriodCompleted = previousPeriodCompleted,
                    completionRate = completionRate,
                    tasksByPriority = tasksByPriority,
                    weeklyCompletion = weeklyCompletion,
                    pomodoroStats = pomodoroStats,
                    dailyPomodoros = dailyPomodoros,
                    streakDays = streakDays,
                    isLoading = false
                )
            }
        }
    }

    fun setPeriod(period: StatsPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadStats()
    }

    private fun buildWeeklyCompletion(tasks: List<com.dayplan.app.data.entity.Task>): List<DateCount> {
        val today = LocalDate.now()
        return (6 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val count = tasks.count { task ->
                task.completedAt?.toLocalDate() == date
            }
            DateCount(date, count)
        }
    }

    private suspend fun buildPomodoroStats(): PomodoroStats {
        val today = LocalDate.now()
        val period = _uiState.value.selectedPeriod
        val startDate = when (period) {
            StatsPeriod.WEEK -> today.minusDays(7)
            StatsPeriod.MONTH -> today.minusMonths(1)
            StatsPeriod.ALL -> today.minusYears(5)
        }
        val startMillis = startDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMillis = System.currentTimeMillis()
        val sessions = pomodoroRepository.getSessionsInDateRange(startMillis, endMillis).first()
        val todayStart = today.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val todaySessions = sessions.filter { it.startTime >= todayStart }

        return PomodoroStats(
            totalSessions = sessions.size,
            totalFocusMinutes = sessions.sumOf { (it.duration / 60000).toInt() },
            todaySessions = todaySessions.size,
            todayFocusMinutes = todaySessions.sumOf { (it.duration / 60000).toInt() }
        )
    }

    private suspend fun buildDailyPomodoros(): List<DateCount> {
        val today = LocalDate.now()
        val sessions = pomodoroRepository.getSessionsInDateRange(
            today.minusDays(6).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli(),
            System.currentTimeMillis()
        ).first()
        return (6 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val startOfDay = date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
            val endOfDay = date.plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
            val count = sessions.count { it.startTime in startOfDay until endOfDay }
            DateCount(date, count)
        }
    }

    private fun calculateStreak(tasks: List<com.dayplan.app.data.entity.Task>): Int {
        val completedDates = tasks
            .filter { it.status == TaskStatus.COMPLETED && it.completedAt != null }
            .map { it.completedAt!!.toLocalDate() }
            .toSet()
            .sortedDescending()

        if (completedDates.isEmpty()) return 0

        var streak = 0
        var currentDate = LocalDate.now()

        if (currentDate !in completedDates) {
            currentDate = currentDate.minusDays(1)
        }

        while (currentDate in completedDates) {
            streak++
            currentDate = currentDate.minusDays(1)
        }

        return streak
    }
}
