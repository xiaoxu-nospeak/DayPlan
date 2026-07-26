package com.dayplan.app.ui.screens.task

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.entity.Attachment
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.RepeatType
import com.dayplan.app.data.entity.SubTask
import com.dayplan.app.data.entity.Tag
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskList
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.data.repository.AttachmentRepository
import com.dayplan.app.data.repository.TagRepository
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

data class TaskDetailUiState(
    val task: Task? = null,
    val subTasks: List<SubTask> = emptyList(),
    val taskLists: List<TaskList> = emptyList(),
    val isEditing: Boolean = false,
    val hasUnsavedChanges: Boolean = false,
    val isLoading: Boolean = true,
    val isNewTask: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
)

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository,
    private val tagRepository: TagRepository,
    private val attachmentRepository: AttachmentRepository
) : ViewModel() {

    private val taskId: Long? = savedStateHandle.get<Long>("taskId")?.takeIf { it != -1L }

    private val _task = MutableStateFlow<Task?>(null)
    private val _subTasks = MutableStateFlow<List<SubTask>>(emptyList())
    private val _isEditing = MutableStateFlow(false)
    private val _hasUnsavedChanges = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(true)
    private val _isSaved = MutableStateFlow(false)
    private val _isDeleted = MutableStateFlow(false)

    val taskLists: StateFlow<List<TaskList>> = taskRepository.getAllLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val tags: StateFlow<List<Tag>> = if (taskId != null) {
        tagRepository.getTagsForTask(taskId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    val allTags: StateFlow<List<Tag>> = tagRepository.getAllTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attachments: StateFlow<List<Attachment>> = if (taskId != null) {
        attachmentRepository.getAttachmentsForTask(taskId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    val uiState: StateFlow<TaskDetailUiState> = combine(
        _task, _subTasks, _isEditing, _hasUnsavedChanges, _isLoading, _isSaved, _isDeleted
    ) { values ->
        TaskDetailUiState(
            task = values[0] as Task?,
            subTasks = values[1] as List<SubTask>,
            isEditing = values[2] as Boolean,
            hasUnsavedChanges = values[3] as Boolean,
            isLoading = values[4] as Boolean,
            isNewTask = taskId == null,
            isSaved = values[5] as Boolean,
            isDeleted = values[6] as Boolean
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskDetailUiState())

    init {
        loadTask()
    }

    fun loadTask() {
        viewModelScope.launch {
            _isLoading.value = true
            if (taskId != null) {
                taskRepository.getTaskById(taskId).collect { task ->
                    _task.value = task
                    task?.let {
                        _subTasks.value = taskRepository.getSubTasksForTask(it.id).first()
                    }
                    _isLoading.value = false
                }
            } else {
                val dueDateEpochDay = savedStateHandle.get<Long>("dueDate")?.takeIf { it != -1L }
                val dueTimeSecondOfDay = savedStateHandle.get<Long>("dueTime")?.takeIf { it != -1L }
                val initialListId = savedStateHandle.get<Long>("listId")?.takeIf { it != -1L }
                val initialDueDate = dueDateEpochDay?.let { LocalDate.ofEpochDay(it) }
                val initialDueTime = dueTimeSecondOfDay?.let { seconds ->
                    (initialDueDate ?: LocalDate.now()).atStartOfDay().plusSeconds(seconds)
                }
                _task.value = Task(
                    id = 0,
                    title = "",
                    description = "",
                    isImportant = false,
                    priority = Priority.MEDIUM,
                    dueDate = initialDueDate,
                    dueTime = initialDueTime,
                    repeatType = RepeatType.NONE,
                    estimatedPomodoros = 1,
                    listId = initialListId,
                    createdAt = LocalDateTime.now()
                )
                _isEditing.value = true
                _isLoading.value = false
            }
        }
    }

    fun updateTitle(title: String) {
        _task.value = _task.value?.copy(title = title)
        _hasUnsavedChanges.value = true
    }

    fun updateDescription(description: String) {
        _task.value = _task.value?.copy(description = description)
        _hasUnsavedChanges.value = true
    }

    fun updatePriority(priority: Priority) {
        _task.value = _task.value?.copy(priority = priority)
        _hasUnsavedChanges.value = true
    }

    fun updateDueDate(dueDate: LocalDate?) {
        _task.value = _task.value?.copy(dueDate = dueDate)
        _hasUnsavedChanges.value = true
    }

    fun updateRepeatType(repeatType: RepeatType) {
        _task.value = _task.value?.copy(repeatType = repeatType)
        _hasUnsavedChanges.value = true
    }

    fun toggleImportant() {
        _task.value = _task.value?.let { it.copy(isImportant = !it.isImportant) }
        _hasUnsavedChanges.value = true
    }

    fun toggleTaskStatus() {
        _task.value = _task.value?.let {
            val newStatus = if (it.status == TaskStatus.COMPLETED) TaskStatus.PENDING else TaskStatus.COMPLETED
            val completedAt = if (newStatus == TaskStatus.COMPLETED) LocalDateTime.now() else null
            it.copy(status = newStatus, completedAt = completedAt)
        }
        _hasUnsavedChanges.value = true
    }

    fun updateEstimatedPomodoros(count: Int) {
        _task.value = _task.value?.copy(estimatedPomodoros = count.coerceAtLeast(1))
        _hasUnsavedChanges.value = true
    }

    fun updateDuration(durationMinutes: Int?) {
        _task.value = _task.value?.copy(durationMinutes = durationMinutes)
        _hasUnsavedChanges.value = true
    }

    fun updateList(listId: Long?) {
        _task.value = _task.value?.copy(listId = listId)
        _hasUnsavedChanges.value = true
    }

    fun addSubTask(title: String) {
        viewModelScope.launch {
            val task = _task.value ?: return@launch
            val subTaskId = if (task.id != 0L) {
                taskRepository.insertSubTask(
                    SubTask(id = 0, taskId = task.id, title = title, isCompleted = false)
                )
            } else {
                0L
            }
            _subTasks.value = _subTasks.value + SubTask(
                id = subTaskId,
                taskId = task.id,
                title = title,
                isCompleted = false
            )
            _hasUnsavedChanges.value = true
        }
    }

    fun toggleSubTask(subTaskId: Long) {
        viewModelScope.launch {
            val updated = _subTasks.value.map { sub ->
                if (sub.id == subTaskId) {
                    val toggled = sub.copy(isCompleted = !sub.isCompleted)
                    if (toggled.id != 0L) {
                        taskRepository.updateSubTask(toggled)
                    }
                    toggled
                } else sub
            }
            _subTasks.value = updated
        }
    }

    fun deleteSubTask(subTaskId: Long) {
        viewModelScope.launch {
            val subTask = _subTasks.value.find { it.id == subTaskId } ?: return@launch
            taskRepository.deleteSubTask(subTask)
            _subTasks.value = _subTasks.value.filter { it.id != subTaskId }
            _hasUnsavedChanges.value = true
        }
    }

    fun createTag(name: String, color: Long = 0xFF4285F4) {
        viewModelScope.launch {
            val tagId = tagRepository.insertTag(Tag(name = name, color = color))
            taskId?.let { tagRepository.addTagToTask(it, tagId) }
        }
    }

    fun addTagToTask(tagId: Long) {
        viewModelScope.launch {
            taskId?.let { tagRepository.addTagToTask(it, tagId) }
        }
    }

    fun removeTagFromTask(tagId: Long) {
        viewModelScope.launch {
            taskId?.let { tagRepository.removeTagFromTask(it, tagId) }
        }
    }

    fun addAttachment(fileName: String, mimeType: String, uri: String, fileSize: Long = 0) {
        viewModelScope.launch {
            taskId?.let {
                attachmentRepository.insertAttachment(
                    Attachment(taskId = it, fileName = fileName, mimeType = mimeType, uri = uri, fileSize = fileSize)
                )
            }
        }
    }

    fun deleteAttachment(id: Long) {
        viewModelScope.launch {
            attachmentRepository.deleteAttachment(id)
        }
    }

    fun saveTask() {
        viewModelScope.launch {
            val task = _task.value ?: return@launch
            val updatedTask = if (task.id == 0L) {
                val newId = taskRepository.insertTask(task)
                val newTask = task.copy(id = newId)
                val persistedSubTasks = _subTasks.value.map { sub ->
                    val subId = taskRepository.insertSubTask(
                        sub.copy(taskId = newId)
                    )
                    sub.copy(id = subId, taskId = newId)
                }
                _subTasks.value = persistedSubTasks
                newTask
            } else {
                val toSave = task.copy(updatedAt = LocalDateTime.now())
                taskRepository.updateTask(toSave)
                toSave
            }
            _task.value = updatedTask
            _hasUnsavedChanges.value = false
            _isSaved.value = true
        }
    }

    fun deleteTask() {
        viewModelScope.launch {
            val task = _task.value ?: return@launch
            if (task.id != 0L) {
                taskRepository.deleteTaskById(task.id)
            }
            _isDeleted.value = true
        }
    }

    fun clearSavedFlag() {
        _isSaved.value = false
    }

    fun clearDeletedFlag() {
        _isDeleted.value = false
    }
}
