package com.dayplan.app.ui.screens.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskList
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListUiState(
    val taskList: TaskList? = null,
    val tasks: List<Task> = emptyList(),
    val isEditing: Boolean = false,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false,
    val selectedTaskIds: Set<Long> = emptySet(),
    val isBatchMode: Boolean = false
)

@HiltViewModel
class ListViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val listId: Long = savedStateHandle.get<Long>("listId") ?: -1L

    private val _taskList = MutableStateFlow<TaskList?>(null)
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    private val _isEditing = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(true)
    private val _isDeleted = MutableStateFlow(false)
    private val _selectedTaskIds = MutableStateFlow<Set<Long>>(emptySet())

    val uiState: StateFlow<ListUiState> = combine(
        _taskList, _tasks, _isEditing, _isLoading, _isDeleted, _selectedTaskIds
    ) { values ->
        val selectedIds = values[5] as Set<Long>
        ListUiState(
            taskList = values[0] as TaskList?,
            tasks = values[1] as List<Task>,
            isEditing = values[2] as Boolean,
            isLoading = values[3] as Boolean,
            isDeleted = values[4] as Boolean,
            selectedTaskIds = selectedIds,
            isBatchMode = selectedIds.isNotEmpty()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListUiState())

    val taskLists: StateFlow<List<TaskList>> = taskRepository.getAllLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        loadList()
    }

    fun loadList() {
        viewModelScope.launch {
            _isLoading.value = true
            taskRepository.getListById(listId).collect { list ->
                _taskList.value = list
                _isLoading.value = false
            }
        }
        viewModelScope.launch {
            taskRepository.getTasksByListId(listId).collect { tasks ->
                _tasks.value = tasks
            }
        }
    }

    fun renameList(newName: String) {
        viewModelScope.launch {
            val current = _taskList.value ?: return@launch
            val updated = current.copy(name = newName)
            taskRepository.updateList(updated)
            _taskList.value = updated
        }
    }

    fun deleteList() {
        viewModelScope.launch {
            val current = _taskList.value ?: return@launch
            taskRepository.deleteList(current)
            _isDeleted.value = true
        }
    }

    fun toggleComplete(taskId: Long) {
        viewModelScope.launch {
            taskRepository.toggleTaskComplete(taskId)
        }
    }

    fun postponeTask(taskId: Long) {
        viewModelScope.launch {
            val task = _tasks.value.find { it.id == taskId } ?: return@launch
            val tomorrow = java.time.LocalDate.now().plusDays(1)
            taskRepository.updateTask(task.copy(dueDate = tomorrow, updatedAt = java.time.LocalDateTime.now()))
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.deleteTaskById(taskId)
        }
    }

    fun clearDeletedFlag() {
        _isDeleted.value = false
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
                val task = _tasks.value.find { it.id == id } ?: return@forEach
                taskRepository.updateTask(task.copy(listId = listId))
            }
            _selectedTaskIds.value = emptySet()
        }
    }

    suspend fun moveTask(fromIndex: Int, toIndex: Int) {
        val currentTasks = uiState.value.tasks.toMutableList()
        if (fromIndex in currentTasks.indices && toIndex in currentTasks.indices) {
            val item = currentTasks.removeAt(fromIndex)
            currentTasks.add(toIndex, item)
            currentTasks.forEachIndexed { index, task ->
                taskRepository.updateTaskSortOrder(task.id, index)
            }
        }
    }
}
