package com.dayplan.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.dao.SubTaskProgress
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.SubTask
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskList
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val tasks: List<Task> = emptyList(),
    val taskLists: List<TaskList> = emptyList(),
    val selectedListId: Long? = null,
    val overdueTasks: List<Task> = emptyList(),
    val todayTasks: List<Task> = emptyList(),
    val importantTasks: List<Task> = emptyList(),
    val tasksBySection: Map<String, List<Task>> = emptyMap(),
    val searchQuery: String = "",
    val subTaskProgress: Map<Long, Pair<Int, Int>> = emptyMap(),
    val selectedTaskIds: Set<Long> = emptySet(),
    val isBatchMode: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _selectedListId = MutableStateFlow<Long?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(true)
    private val _selectedTaskIds = MutableStateFlow<Set<Long>>(emptySet())

    private var pendingDeleteTask: Task? = null
    private var pendingDeleteJob: Job? = null
    private var pendingDeleteOriginalStatus: TaskStatus? = null

    private val allTasks: StateFlow<List<Task>> = taskRepository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val taskLists: StateFlow<List<TaskList>> = taskRepository.getAllLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val subTaskProgressFlow: StateFlow<List<SubTaskProgress>> = taskRepository.getAllSubTaskProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _expandedSubTasks = MutableStateFlow<Map<Long, List<SubTask>>>(emptyMap())
    val expandedSubTasks: StateFlow<Map<Long, List<SubTask>>> = _expandedSubTasks

    val uiState: StateFlow<HomeUiState> = combine(
        allTasks,
        taskLists,
        _selectedListId,
        _isLoading,
        _searchQuery,
        subTaskProgressFlow,
        _selectedTaskIds
    ) { values ->
        val tasks = values[0] as List<Task>
        val lists = values[1] as List<TaskList>
        val selectedListId = values[2] as Long?
        val isLoading = values[3] as Boolean
        val query = values[4] as String
        val subTaskProgressList = values[5] as List<SubTaskProgress>
        val selectedIds = values[6] as Set<Long>
        val today = LocalDate.now()
        val filteredTasks = if (selectedListId == null) {
            tasks
        } else {
            tasks.filter { it.listId == selectedListId }
        }.filter { it.status != TaskStatus.CANCELLED }
        .let { list ->
            if (query.isBlank()) list
            else list.filter { it.title.contains(query, ignoreCase = true) }
        }

        val overdueTasks = filteredTasks.filter { task ->
            task.status != TaskStatus.COMPLETED && task.dueDate != null && task.dueDate!!.isBefore(today)
        }
        val todayTasks = filteredTasks.filter { task ->
            task.status != TaskStatus.COMPLETED && task.dueDate != null && task.dueDate!! == today
        }
        val importantTasks = filteredTasks.filter { task ->
            task.status != TaskStatus.COMPLETED && task.isImportant
        }

        val categorizedIds = (overdueTasks + todayTasks + importantTasks).map { it.id }.toSet()
        val otherTasks = filteredTasks.filter { it.id !in categorizedIds }
        val tasksBySection = buildMap {
            if (overdueTasks.isNotEmpty()) put("Overdue", overdueTasks)
            if (todayTasks.isNotEmpty()) put("Today", todayTasks)
            if (importantTasks.isNotEmpty()) put("Important", importantTasks)
            if (otherTasks.isNotEmpty()) put("All Tasks", otherTasks)
        }

        val subTaskProgress = subTaskProgressList.associate { it.taskId to Pair(it.total, it.completed) }

        HomeUiState(
            isLoading = isLoading,
            tasks = filteredTasks,
            taskLists = lists,
            selectedListId = selectedListId,
            overdueTasks = overdueTasks,
            todayTasks = todayTasks,
            importantTasks = importantTasks,
            tasksBySection = tasksBySection,
            searchQuery = query,
            subTaskProgress = subTaskProgress,
            selectedTaskIds = selectedIds,
            isBatchMode = selectedIds.isNotEmpty()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            _isLoading.value = false
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            // Data is reactive (Room Flow); brief delay for visual feedback
            kotlinx.coroutines.delay(300)
            _isLoading.value = false
        }
    }

    fun toggleTaskComplete(taskId: Long) {
        viewModelScope.launch {
            taskRepository.toggleTaskComplete(taskId)
        }
    }

    fun postponeTask(taskId: Long) {
        viewModelScope.launch {
            val task = allTasks.value.find { it.id == taskId } ?: return@launch
            val tomorrow = LocalDate.now().plusDays(1)
            taskRepository.updateTask(task.copy(dueDate = tomorrow, updatedAt = java.time.LocalDateTime.now()))
        }
    }

    fun updateTaskPriority(taskId: Long, priority: Priority) {
        viewModelScope.launch {
            val task = allTasks.value.find { it.id == taskId } ?: return@launch
            taskRepository.updateTask(task.copy(priority = priority, updatedAt = java.time.LocalDateTime.now()))
        }
    }

    fun scheduleTaskToDate(taskId: Long, date: LocalDate) {
        viewModelScope.launch {
            val task = allTasks.value.find { it.id == taskId } ?: return@launch
            taskRepository.updateTask(task.copy(dueDate = date, updatedAt = java.time.LocalDateTime.now()))
        }
    }

    fun moveTaskToList(taskId: Long, listId: Long?) {
        viewModelScope.launch {
            val task = allTasks.value.find { it.id == taskId } ?: return@launch
            taskRepository.updateTask(task.copy(listId = listId, updatedAt = java.time.LocalDateTime.now()))
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            val task = allTasks.value.find { it.id == taskId } ?: return@launch
            pendingDeleteTask = task
            pendingDeleteOriginalStatus = task.status
            // Hide the task from the list immediately (soft delete via status)
            taskRepository.updateTaskStatus(taskId, TaskStatus.CANCELLED, null)
            // Schedule hard delete after snackbar duration (4 seconds)
            pendingDeleteJob?.cancel()
            pendingDeleteJob = viewModelScope.launch {
                kotlinx.coroutines.delay(4000)
                taskRepository.deleteTaskById(taskId)
                pendingDeleteTask = null
            }
        }
    }

    fun undoDeleteTask() {
        viewModelScope.launch {
            pendingDeleteJob?.cancel()
            pendingDeleteTask?.let { task ->
                taskRepository.updateTaskStatus(task.id, pendingDeleteOriginalStatus ?: TaskStatus.PENDING, null)
            }
            pendingDeleteTask = null
            pendingDeleteOriginalStatus = null
        }
    }

    fun selectList(listId: Long?) {
        _selectedListId.value = listId
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleTaskSelection(taskId: Long) {
        _selectedTaskIds.update { current ->
            if (taskId in current) current - taskId else current + taskId
        }
    }

    fun selectAllTasks() {
        _selectedTaskIds.value = uiState.value.tasks.map { it.id }.toSet()
    }

    fun clearSelection() {
        _selectedTaskIds.value = emptySet()
    }

    fun batchDeleteTasks() {
        viewModelScope.launch {
            val ids = _selectedTaskIds.value.toList()
            ids.forEach { taskRepository.deleteTaskById(it) }
            _selectedTaskIds.value = emptySet()
        }
    }

    fun batchMoveTasks(listId: Long?) {
        viewModelScope.launch {
            val ids = _selectedTaskIds.value.toList()
            ids.forEach { id ->
                val task = allTasks.value.find { it.id == id } ?: return@forEach
                taskRepository.updateTask(task.copy(listId = listId))
            }
            _selectedTaskIds.value = emptySet()
        }
    }

    fun loadSubTasksForTask(taskId: Long) {
        viewModelScope.launch {
            val subs = taskRepository.getSubTasksForTask(taskId).first()
            _expandedSubTasks.update { it + (taskId to subs) }
        }
    }

    fun toggleSubTask(taskId: Long, subTaskId: Long) {
        viewModelScope.launch {
            val subs = _expandedSubTasks.value[taskId] ?: return@launch
            val sub = subs.find { it.id == subTaskId } ?: return@launch
            taskRepository.toggleSubTaskCompletion(subTaskId, !sub.isCompleted)
            val updated = taskRepository.getSubTasksForTask(taskId).first()
            _expandedSubTasks.update { it + (taskId to updated) }
        }
    }
}
