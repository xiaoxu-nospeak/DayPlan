package com.dayplan.app.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class SearchFilters(
    val priority: Priority? = null,
    val status: TaskStatus? = null,
    val listId: Long? = null
)

data class SearchUiState(
    val query: String = "",
    val results: List<Task> = emptyList(),
    val isSearching: Boolean = false,
    val filters: SearchFilters = SearchFilters()
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _filters = MutableStateFlow(SearchFilters())
    private val _isSearching = MutableStateFlow(false)

    private val debouncedQuery = _query
        .debounce(300L)
        .distinctUntilChanged()

    val uiState: StateFlow<SearchUiState> = combine(
        debouncedQuery,
        _filters,
        _isSearching,
        taskRepository.getAllTasks()
    ) { values ->
        val query = values[0] as String
        val filters = values[1] as SearchFilters
        val isSearching = values[2] as Boolean
        val allTasks = values[3] as List<*>
        @Suppress("UNCHECKED_CAST")
        val tasks = allTasks as List<Task>
        val filtered = filterTasks(tasks, query, filters)
        SearchUiState(
            query = _query.value,
            results = filtered,
            isSearching = isSearching,
            filters = filters
        )
    }.onEach {
        _isSearching.value = false
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SearchUiState()
    )

    fun search(query: String) {
        _query.value = query
        _isSearching.value = true
    }

    fun setFilterPriority(priority: Priority?) {
        _filters.update { it.copy(priority = priority) }
    }

    fun setFilterStatus(status: TaskStatus?) {
        _filters.update { it.copy(status = status) }
    }

    fun setFilterList(listId: Long?) {
        _filters.update { it.copy(listId = listId) }
    }

    fun clearFilters() {
        _filters.value = SearchFilters()
    }

    private fun filterTasks(
        tasks: List<Task>,
        query: String,
        filters: SearchFilters
    ): List<Task> {
        return tasks.filter { task ->
            val matchesQuery = query.isBlank() ||
                task.title.contains(query, ignoreCase = true) ||
                (task.description?.contains(query, ignoreCase = true) == true)

            val matchesPriority = filters.priority == null ||
                task.priority == filters.priority

            val matchesStatus = filters.status == null ||
                task.status == filters.status

            val matchesList = filters.listId == null ||
                task.listId == filters.listId

            matchesQuery && matchesPriority && matchesStatus && matchesList
        }
    }
}
