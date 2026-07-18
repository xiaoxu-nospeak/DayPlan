package com.dayplan.app.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class CalendarUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val currentMonth: YearMonth = YearMonth.from(LocalDate.now()),
    val tasksForDate: List<Task> = emptyList(),
    val monthDays: Map<LocalDate, Int> = emptyMap(),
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
    private val _isLoading = MutableStateFlow(true)

    val uiState: StateFlow<CalendarUiState> = combine(
        _selectedDate, _currentMonth, _tasksForDate, _monthDays, _isLoading
    ) { values ->
        CalendarUiState(
            selectedDate = values[0] as LocalDate,
            currentMonth = values[1] as YearMonth,
            tasksForDate = values[2] as List<Task>,
            monthDays = values[3] as Map<LocalDate, Int>,
            isLoading = values[4] as Boolean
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
        // Reactive: automatically compute month days whenever month or tasks change
        viewModelScope.launch {
            combine(_currentMonth, taskRepository.getAllTasks()) { month, allTasks ->
                val monthStart = month.atDay(1)
                val monthEnd = month.atEndOfMonth()
                allTasks
                    .filter { it.dueDate != null && !it.dueDate!!.isBefore(monthStart) && !it.dueDate!!.isAfter(monthEnd) }
                    .groupBy { it.dueDate!! }
                    .mapValues { it.value.size }
            }.collect { map ->
                _monthDays.value = map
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
    }

    fun toggleTaskComplete(taskId: Long) {
        viewModelScope.launch {
            taskRepository.toggleTaskComplete(taskId)
        }
    }
}
