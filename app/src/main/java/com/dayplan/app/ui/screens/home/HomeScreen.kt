package com.dayplan.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dayplan.app.R
import com.dayplan.app.ui.components.EmptyState
import com.dayplan.app.ui.components.TaskItem
import com.dayplan.app.ui.theme.DayPlanSpacing
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onTaskClick: (Long) -> Unit,
    onAddTask: () -> Unit,
    onListClick: (Long) -> Unit,
    onNavigateToSearch: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { onNavigateToSearch() }) {
                        Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTask,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_task))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                ListFilterChips(
                    taskLists = uiState.taskLists,
                    selectedListId = uiState.selectedListId,
                    onListSelected = { viewModel.selectList(it) },
                    onListClick = onListClick
                )

                if (uiState.tasks.isEmpty() && !uiState.isLoading) {
                    EmptyState(
                        icon = Icons.Filled.TaskAlt,
                        message = stringResource(R.string.empty_tasks_title),
                        actionLabel = stringResource(R.string.add_task),
                        onAction = onAddTask,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = DayPlanSpacing.screenHorizontal,
                            end = DayPlanSpacing.screenHorizontal,
                            top = 0.dp,
                            bottom = 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(DayPlanSpacing.itemSpacing)
                    ) {
                        uiState.tasksBySection.forEach { (sectionName, tasks) ->
                            item(key = "header_$sectionName") {
                                SectionHeader(sectionName = sectionName)
                            }
                            items(
                                items = tasks,
                                key = { "${sectionName}_${it.id}" }
                            ) { task ->
                                val progress = uiState.subTaskProgress[task.id]
                                val deleteDismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value == SwipeToDismissBoxValue.StartToEnd) {
                                            viewModel.deleteTask(task.id)
                                            coroutineScope.launch {
                                                val result = snackbarHostState.showSnackbar(
                                                    message = "Task deleted",
                                                    actionLabel = "Undo",
                                                    withDismissAction = true
                                                )
                                                if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                                                    viewModel.undoDeleteTask()
                                                }
                                            }
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                )
                                SwipeToDismissBox(
                                    state = deleteDismissState,
                                    enableDismissFromEndToStart = false,
                                    backgroundContent = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(MaterialTheme.colorScheme.error)
                                                .padding(horizontal = 20.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.onError
                                            )
                                        }
                                    }
                                ) {
                                    TaskItem(
                                        task = task,
                                        onToggleComplete = { viewModel.toggleTaskComplete(task.id) },
                                        onClick = { onTaskClick(task.id) },
                                        subTaskTotal = progress?.first ?: 0,
                                        subTaskCompleted = progress?.second ?: 0,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListFilterChips(
    taskLists: List<com.dayplan.app.data.entity.TaskList>,
    selectedListId: Long?,
    onListSelected: (Long?) -> Unit,
    onListClick: (Long) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = DayPlanSpacing.screenHorizontal, vertical = DayPlanSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(DayPlanSpacing.sm)
    ) {
        AssistChip(
            onClick = { onListSelected(null) },
            label = { Text(stringResource(R.string.filter_all)) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = if (selectedListId == null) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                labelColor = if (selectedListId == null) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        )
        taskLists.forEach { list ->
            AssistChip(
                onClick = { onListSelected(list.id) },
                label = { Text(list.name) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.open_list),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onListClick(list.id) }
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (selectedListId == list.id) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    labelColor = if (selectedListId == list.id) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            )
        }
    }
}

@Composable
private fun SectionHeader(sectionName: String) {
    val displayText = when (sectionName) {
        "Overdue" -> stringResource(R.string.filter_overdue)
        "Today" -> stringResource(R.string.filter_today)
        "Important" -> stringResource(R.string.filter_important)
        else -> stringResource(R.string.section_all_tasks)
    }

    val color: Color
    val icon: ImageVector?
    when (sectionName) {
        "Overdue" -> {
            color = MaterialTheme.colorScheme.error
            icon = null
        }
        "Today" -> {
            color = MaterialTheme.colorScheme.primary
            icon = null
        }
        "Important" -> {
            color = MaterialTheme.colorScheme.tertiary
            icon = Icons.Default.Star
        }
        else -> {
            color = MaterialTheme.colorScheme.onSurface
            icon = null
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(DayPlanSpacing.md))
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            shape = MaterialTheme.shapes.small
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DayPlanSpacing.md, vertical = DayPlanSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = color
                )
            }
        }
    }
}
