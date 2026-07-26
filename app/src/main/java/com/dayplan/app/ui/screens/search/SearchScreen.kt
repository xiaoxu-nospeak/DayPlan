package com.dayplan.app.ui.screens.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dayplan.app.R
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.ui.components.EmptyState
import com.dayplan.app.ui.components.PriorityDot
import com.dayplan.app.ui.components.SearchResultCard
import com.dayplan.app.ui.theme.DayPlanSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onTaskClick: (Long) -> Unit,
    onNavigateBack: () -> Unit = {},
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.search_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search bar
            OutlinedTextField(
                value = uiState.query,
                onValueChange = { viewModel.search(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DayPlanSpacing.screenHorizontal, vertical = DayPlanSpacing.sm),
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search_title)
                    )
                },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.search("") }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = stringResource(R.string.clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge
            )

            // Filter chips
            FilterChipsRow(
                filters = uiState.filters,
                onPriorityChanged = { viewModel.setFilterPriority(it) },
                onStatusChanged = { viewModel.setFilterStatus(it) },
                onClearFilters = { viewModel.clearFilters() }
            )

            // Results
            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (uiState.results.isEmpty() && uiState.query.isNotEmpty()) {
                    EmptyState(
                        icon = Icons.Filled.Search,
                        message = stringResource(R.string.search_empty_result),
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (uiState.results.isEmpty()) {
                    EmptyState(
                        icon = Icons.Filled.Search,
                        message = stringResource(R.string.search_initial_hint),
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = DayPlanSpacing.screenHorizontal,
                            vertical = DayPlanSpacing.sm
                        ),
                        verticalArrangement = Arrangement.spacedBy(DayPlanSpacing.xs)
                    ) {
                        items(
                            items = uiState.results,
                            key = { it.id }
                        ) { task ->
                            SearchResultCard(
                                task = task,
                                listColor = null,
                                onClick = { onTaskClick(task.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipsRow(
    filters: SearchFilters,
    onPriorityChanged: (Priority?) -> Unit,
    onStatusChanged: (TaskStatus?) -> Unit,
    onClearFilters: () -> Unit
) {
    var showPriorityOptions by remember { mutableStateOf(false) }
    var showStatusOptions by remember { mutableStateOf(false) }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DayPlanSpacing.screenHorizontal, vertical = DayPlanSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(DayPlanSpacing.sm)
    ) {
        // Priority filter chip
        item {
            FilterChip(
                selected = filters.priority != null,
                onClick = { showPriorityOptions = !showPriorityOptions },
                label = {
                    Text(
                        if (filters.priority != null) {
                            stringResource(R.string.priority_filter_selected, filters.priority.name.lowercase().replaceFirstChar { it.uppercase() })
                        } else {
                            stringResource(R.string.priority_filter)
                        }
                    )
                }
            )
        }

        // Status filter chip
        item {
            FilterChip(
                selected = filters.status != null,
                onClick = { showStatusOptions = !showStatusOptions },
                label = {
                    Text(
                        if (filters.status != null) {
                            stringResource(R.string.status_filter_selected, filters.status.name.lowercase().replaceFirstChar { it.uppercase() })
                        } else {
                            stringResource(R.string.status_filter)
                        }
                    )
                }
            )
        }

        // Clear filters
        if (filters.priority != null || filters.status != null || filters.listId != null) {
            item {
                FilterChip(
                    selected = false,
                    onClick = onClearFilters,
                    label = { Text(stringResource(R.string.action_clear_all)) }
                )
            }
        }

        // Inline priority options with PriorityDot as leading icon
        if (showPriorityOptions) {
            items(Priority.entries) { priority ->
                FilterChip(
                    selected = filters.priority == priority,
                    onClick = {
                        onPriorityChanged(
                            if (filters.priority == priority) null else priority
                        )
                        showPriorityOptions = false
                    },
                    label = {
                        Text(priority.name.lowercase().replaceFirstChar { it.uppercase() })
                    },
                    leadingIcon = {
                        PriorityDot(
                            priority = priority,
                            size = 8.dp
                        )
                    }
                )
            }
        }

        // Inline status options
        if (showStatusOptions) {
            items(TaskStatus.entries) { status ->
                FilterChip(
                    selected = filters.status == status,
                    onClick = {
                        onStatusChanged(
                            if (filters.status == status) null else status
                        )
                        showStatusOptions = false
                    },
                    label = {
                        Text(status.name.lowercase().replaceFirstChar { it.uppercase() })
                    }
                )
            }
        }
    }
}
