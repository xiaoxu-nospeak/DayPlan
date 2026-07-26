package com.dayplan.app.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dayplan.app.R
import com.dayplan.app.data.entity.Task
import com.dayplan.app.ui.components.EmptyState
import com.dayplan.app.ui.components.ExpandableTaskCard
import com.dayplan.app.ui.components.TaskItem
import com.dayplan.app.ui.components.TaskQuickActionSheet
import com.dayplan.app.ui.theme.DayPlanSpacing
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onTaskClick: (Long) -> Unit,
    onAddTask: () -> Unit,
    onListClick: (Long) -> Unit,
    onNavigateToSearch: () -> Unit = {},
    onNavigateToTemplates: () -> Unit = {},
    onNavigateToHabits: () -> Unit = {},
    onNavigateToPomodoro: (Long) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val expandedSubTasks by viewModel.expandedSubTasks.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var quickActionTask by remember { mutableStateOf<Task?>(null) }
    var expandedTaskId by remember { mutableStateOf<Long?>(null) }
    var showMoveDialog by remember { mutableStateOf(false) }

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
                    IconButton(onClick = { onNavigateToTemplates() }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.templates_title))
                    }
                    IconButton(onClick = { onNavigateToHabits() }) {
                        Icon(Icons.Default.CheckCircleOutline, contentDescription = stringResource(R.string.habits_title))
                    }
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
            AnimatedVisibility(
                visible = !uiState.isBatchMode,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                FloatingActionButton(
                    onClick = onAddTask,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_task))
                }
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
                    val listMap = uiState.taskLists.associateBy { it.id }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = DayPlanSpacing.screenHorizontal,
                            end = DayPlanSpacing.screenHorizontal,
                            top = 0.dp,
                            bottom = 16.dp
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
                                if (uiState.isBatchMode) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem()
                                            .clickable { viewModel.toggleTaskSelection(task.id) }
                                    ) {
                                        Checkbox(
                                            checked = task.id in uiState.selectedTaskIds,
                                            onCheckedChange = { viewModel.toggleTaskSelection(task.id) }
                                        )
                                        TaskItem(
                                            task = task,
                                            onToggleComplete = { viewModel.toggleTaskComplete(task.id) },
                                            onClick = {},
                                            listName = listMap[task.listId]?.name,
                                            listColor = listMap[task.listId]?.color,
                                            listIcon = listMap[task.listId]?.icon,
                                            subTaskTotal = progress?.first ?: 0,
                                            subTaskCompleted = progress?.second ?: 0,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    val isExpanded = expandedTaskId == task.id
                                    ExpandableTaskCard(
                                        task = task,
                                        subTasks = expandedSubTasks[task.id] ?: emptyList(),
                                        subTaskTotal = progress?.first ?: 0,
                                        subTaskCompleted = progress?.second ?: 0,
                                        listColor = listMap[task.listId]?.color,
                                        isExpanded = isExpanded,
                                        onToggleExpand = {
                                            expandedTaskId = if (isExpanded) null else task.id
                                            if (!isExpanded) viewModel.loadSubTasksForTask(task.id)
                                        },
                                        onToggleComplete = { viewModel.toggleTaskComplete(task.id) },
                                        onPostpone = { viewModel.postponeTask(task.id) },
                                        onChangePriority = { quickActionTask = task },
                                        onMoveToList = { quickActionTask = task },
                                        onOpenPomodoro = { onNavigateToPomodoro(task.id) },
                                        onOpenFullEdit = { onTaskClick(task.id) },
                                        onToggleSubTask = { subId -> viewModel.toggleSubTask(task.id, subId) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem()
                                            .combinedClickable(
                                                onClick = {
                                                    expandedTaskId = if (isExpanded) null else task.id
                                                    if (!isExpanded) viewModel.loadSubTasksForTask(task.id)
                                                },
                                                onLongClick = { quickActionTask = task }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                // Batch mode bottom bar
                AnimatedVisibility(
                    visible = uiState.isBatchMode,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it })
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.selected_count, uiState.selectedTaskIds.size),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(onClick = { showMoveDialog = true }) {
                                    Icon(Icons.Default.DriveFileMove, contentDescription = stringResource(R.string.move_to_list))
                                }
                                IconButton(onClick = { viewModel.batchDeleteTasks() }) {
                                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_selected), tint = MaterialTheme.colorScheme.error)
                                }
                                IconButton(onClick = { viewModel.clearSelection() }) {
                                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.deselect_all))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMoveDialog) {
        AlertDialog(
            onDismissRequest = { showMoveDialog = false },
            title = { Text(stringResource(R.string.move_to_list)) },
            text = {
                Column {
                    uiState.taskLists.forEach { list ->
                        TextButton(
                            onClick = {
                                viewModel.batchMoveTasks(list.id)
                                showMoveDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(list.name, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMoveDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    quickActionTask?.let { task ->
        TaskQuickActionSheet(
            task = task,
            taskLists = uiState.taskLists,
            onDismiss = { quickActionTask = null },
            onScheduleToDate = { date ->
                viewModel.scheduleTaskToDate(task.id, date)
                quickActionTask = null
            },
            onChangePriority = { priority ->
                viewModel.updateTaskPriority(task.id, priority)
                quickActionTask = null
            },
            onMoveToList = { listId ->
                viewModel.moveTaskToList(task.id, listId)
                quickActionTask = null
            },
            onComplete = {
                viewModel.toggleTaskComplete(task.id)
                quickActionTask = null
            }
        )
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
        FilterChip(
            selected = selectedListId == null,
            onClick = { onListSelected(null) },
            label = { Text(stringResource(R.string.filter_all), style = MaterialTheme.typography.labelSmall) },
            leadingIcon = {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (selectedListId == null) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
        taskLists.forEach { list ->
            FilterChip(
                selected = selectedListId == list.id,
                onClick = { onListSelected(list.id) },
                label = { Text(list.name, style = MaterialTheme.typography.labelSmall) },
                leadingIcon = {
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(list.color))
                    )
                },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.open_list),
                        modifier = Modifier
                            .size(14.dp)
                            .clickable { onListClick(list.id) },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
private fun SectionHeader(sectionName: String) {
    val (icon, label, color) = when (sectionName) {
        "Overdue" -> Triple(
            Icons.Filled.FlashOn,
            stringResource(R.string.section_overdue_short),
            MaterialTheme.colorScheme.error
        )
        "Today" -> Triple(
            Icons.Filled.WbSunny,
            stringResource(R.string.section_today_short),
            MaterialTheme.colorScheme.primary
        )
        "Important" -> Triple(
            Icons.Filled.Star,
            stringResource(R.string.section_important_short),
            MaterialTheme.colorScheme.tertiary
        )
        else -> Triple(
            Icons.Filled.FormatListBulleted,
            stringResource(R.string.section_all_short),
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = color.copy(alpha = 0.8f)
        )
    }
}
