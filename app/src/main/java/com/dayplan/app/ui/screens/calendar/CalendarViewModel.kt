package com.dayplan.app.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import javax.inject.Inject

data class CalendarUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val currentMonth: YearMonth = YearMonth.from(LocalDate.now()),
    val tasksForDate: List<Task> = emptyList(),
    val monthDays: Map<LocalDate, Int> = emptyMap(),
    val monthDayColors: Map<LocalDate, List<Long>> = emptyMap(),
    val isWeekView: Boolean = false,
    val isDayView: Boolean = false,
    val weekDays: List<LocalDate> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _currentMonth = MutableStateFlow(YearMonth.from(LocalDate.now()))
    private val _tasksForDate = MutableStateFlow<List<Task>>(emptyList())
    private val _monthDays = MutableStateFlow<Map<LocalDate, Int>>(emptyMap())
    private val _monthDayColors = MutableStateFlow<Map<LocalDate, List<Long>>>(emptyMap())
    private val _isWeekView = MutableStateFlow(false)
    private val _isDayView = MutableStateFlow(false)
    private val _weekDays = MutableStateFlow<List<LocalDate>>(emptyList())
    private val _isLoading = MutableStateFlow(true)

    val taskLists: StateFlow<List<com.dayplan.app.data.entity.TaskList>> = taskRepository.getAllLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<CalendarUiState> = combine(
        _selectedDate, _currentMonth, _tasksForDate, _monthDays, _monthDayColors, _isWeekView, _isDayView, _weekDays, _isLoading
    ) { values ->
        CalendarUiState(
            selectedDate = values[0] as LocalDate,
            currentMonth = values[1] as YearMonth,
            tasksForDate = values[2] as List<Task>,
            monthDays = values[3] as Map<LocalDate, Int>,
            monthDayColors = values[4] as Map<LocalDate, List<Long>>,
            isWeekView = values[5] as Boolean,
            isDayView = values[6] as Boolean,
            weekDays = values[7] as List<LocalDate>,
            isLoading = values[8] as Boolean
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState())

    init {
        // Reactive: automatically fetch tasks whenever selected date changes
        viewModelScope.launch {
            _selectedDate.flatMapLatest { date ->
                taskRepository.getTasksByDueDate(date)
            }.collect { tasks ->
                _tasksForDate.value = tasks
                _isLoading.value = false
            }
        }
        // Reactive: automatically compute month days and colors whenever month or tasks change
        viewModelScope.launch {
            combine(_currentMonth, taskRepository.getAllTasks(), taskRepository.getAllLists()) { month, allTasks, allLists ->
                val monthStart = month.atDay(1)
                val monthEnd = month.atEndOfMonth()
                val listColorMap = allLists.associate { it.id to it.color }
                val tasksByDate = allTasks
                    .filter { it.dueDate != null && !it.dueDate!!.isBefore(monthStart) && !it.dueDate!!.isAfter(monthEnd) }
                    .groupBy { it.dueDate!! }
                val countMap = tasksByDate.mapValues { it.value.size }
                val colorMap = tasksByDate.mapValues { (_, tasks) ->
                    tasks.mapNotNull { task -> task.listId?.let { listColorMap[it] } }.distinct().take(3)
                }
                Pair(countMap, colorMap)
            }.collect { (countMap, colorMap) ->
                _monthDays.value = countMap
                _monthDayColors.value = colorMap
            }
        }
        // Reactive: automatically compute week days whenever selected date changes
        viewModelScope.launch {
            _selectedDate.collect { date ->
                val startOfWeek = date.with(DayOfWeek.MONDAY)
                _weekDays.value = (0..6).map { startOfWeek.plusDays(it.toLong()) }
            }
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date

        // If the selected date is in a different month, navigate to it
        val dateMonth = YearMonth.from(date)
        if (dateMonth != _currentMonth.value) {
            _currentMonth.value = dateMonth
        }
    }

    fun navigateMonth(delta: Int) {
        val newMonth = _currentMonth.value.plusMonths(delta.toLong())
        _currentMonth.value = newMonth
        // Keep selectedDate in sync: clamp day to new month's length
        val oldDate = _selectedDate.value
        val newDay = oldDate.dayOfMonth.coerceAtMost(newMonth.lengthOfMonth())
        _selectedDate.value = newMonth.atDay(newDay)
    }

    fun toggleViewMode() {
        when {
            // Month -> Week
            !_isWeekView.value && !_isDayView.value -> {
                _isWeekView.value = true
                _isDayView.value = false
            }
            // Week -> Day
            _isWeekView.value -> {
                _isWeekView.value = false
                _isDayView.value = true
            }
            // Day -> Month
            else -> {
                _isWeekView.value = false
                _isDayView.value = false
            }
        }
    }

    fun navigateWeek(delta: Int) {
        val newDate = _selectedDate.value.plusDays((delta * 7).toLong())
        _selectedDate.value = newDate
        _currentMonth.value = YearMonth.from(newDate)
    }

    fun toggleTaskComplete(taskId: Long) {
        viewModelScope.launch {
            taskRepository.toggleTaskComplete(taskId)
        }
    }

    fun rescheduleTask(taskId: Long, newTime: LocalTime) {
        viewModelScope.launch {
            val task = _tasksForDate.value.find { it.id == taskId } ?: return@launch
            val date = task.dueDate ?: _selectedDate.value
            taskRepository.updateTask(
                task.copy(
                    dueTime = date.atTime(newTime),
                    dueDate = date,
                    updatedAt = java.time.LocalDateTime.now()
                )
            )
        }
    }
}
