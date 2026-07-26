package com.dayplan.app.ui.screens.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskTemplate
import com.dayplan.app.data.repository.TaskRepository
import com.dayplan.app.data.repository.TemplateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TemplatesUiState(
    val templates: List<TaskTemplate> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class TemplatesViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val templateRepository: TemplateRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)

    val templates: StateFlow<List<TaskTemplate>> = templateRepository.getAllTemplates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<TemplatesUiState> = combine(
        templates, _isLoading
    ) { templates, isLoading ->
        TemplatesUiState(templates = templates, isLoading = isLoading)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TemplatesUiState())

    init { _isLoading.value = false }

    fun createTemplate(name: String, title: String, description: String = "", priority: Priority = Priority.MEDIUM) {
        viewModelScope.launch {
            templateRepository.insertTemplate(
                TaskTemplate(name = name, title = title, description = description, priority = priority)
            )
        }
    }

    fun deleteTemplate(id: Long) {
        viewModelScope.launch { templateRepository.deleteTemplate(id) }
    }

    private val _templateUsedEvent = MutableSharedFlow<Long>()
    val templateUsedEvent = _templateUsedEvent.asSharedFlow()

    fun useTemplate(template: TaskTemplate) {
        viewModelScope.launch {
            val taskId = taskRepository.insertTask(
                Task(
                    title = template.title,
                    description = template.description,
                    priority = template.priority,
                    repeatType = template.repeatType,
                    estimatedPomodoros = template.estimatedPomodoros,
                    listId = template.listId
                )
            )
            _templateUsedEvent.emit(taskId)
        }
    }
}
