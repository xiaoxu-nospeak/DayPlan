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
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListUiState(
    val taskList: TaskList? = null,
    val tasks: List<Task> = emptyList(),
    val isEditing: Boolean = false,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false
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

    val uiState: StateFlow<ListUiState> = combine(
        _taskList, _tasks, _isEditing, _isLoading, _isDeleted
    ) { values ->
        ListUiState(
            taskList = values[0] as TaskList?,
            tasks = values[1] as List<Task>,
            isEditing = values[2] as Boolean,
            isLoading = values[3] as Boolean,
            isDeleted = values[4] as Boolean
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListUiState())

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

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.deleteTaskById(taskId)
        }
    }

    fun clearDeletedFlag() {
        _isDeleted.value = false
    }
}
