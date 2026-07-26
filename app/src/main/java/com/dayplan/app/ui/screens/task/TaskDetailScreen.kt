package com.dayplan.app.ui.screens.task

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dayplan.app.data.entity.Attachment
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.RepeatType
import com.dayplan.app.data.entity.Tag
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.R
import com.dayplan.app.ui.components.MarkdownText
import com.dayplan.app.ui.components.PriorityPicker
import com.dayplan.app.ui.components.TypeIconRow
import com.dayplan.app.ui.theme.DayPlanSpacing
import com.dayplan.app.util.DateUtils
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun RepeatType.displayName(): String = when (this) {
    RepeatType.NONE -> stringResource(R.string.repeat_none)
    RepeatType.DAILY -> stringResource(R.string.repeat_daily)
    RepeatType.WEEKLY -> stringResource(R.string.repeat_weekly)
    RepeatType.MONTHLY -> stringResource(R.string.repeat_monthly)
    RepeatType.YEARLY -> stringResource(R.string.repeat_yearly)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskDetailScreen(
    taskId: Long?,
    onNavigateBack: () -> Unit,
    onNavigateToPomodoro: (Long) -> Unit = {},
    viewModel: TaskDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val taskLists by viewModel.taskLists.collectAsStateWithLifecycle()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showUnsavedChangesDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showRepeatMenu by remember { mutableStateOf(false) }
    var showListMenu by remember { mutableStateOf(false) }
    var newSubTaskTitle by remember { mutableStateOf("") }
    var showDescriptionPreview by remember { mutableStateOf(false) }
    var showMoreOptions by remember { mutableStateOf(false) }

    val titleFocusRequester = remember { FocusRequester() }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.clearSavedFlag()
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            viewModel.clearDeletedFlag()
            onNavigateBack()
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_task_title)) },
            text = { Text(stringResource(R.string.delete_task_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteTask()
                }) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showUnsavedChangesDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedChangesDialog = false },
            title = { Text(stringResource(R.string.unsaved_changes_title)) },
            text = { Text(stringResource(R.string.unsaved_changes_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showUnsavedChangesDialog = false
                    onNavigateBack()
                }) {
                    Text(stringResource(R.string.action_discard), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnsavedChangesDialog = false }) {
                    Text(stringResource(R.string.action_keep_editing))
                }
            }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.task?.dueDate
                ?.atStartOfDay(ZoneId.systemDefault())
                ?.toInstant()
                ?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        viewModel.updateDueDate(date)
                    }
                    showDatePicker = false
                }) {
                    Text(stringResource(R.string.action_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val context = LocalContext.current
    val attachmentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
            val fileName = uri.lastPathSegment ?: "unknown"
            viewModel.addAttachment(fileName = fileName, mimeType = mimeType, uri = uri.toString())
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (taskId == null) stringResource(R.string.new_task) else stringResource(R.string.task_details),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (uiState.hasUnsavedChanges) {
                            showUnsavedChangesDialog = true
                        } else {
                            onNavigateBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.saveTask() }) {
                        Icon(Icons.Default.Save, contentDescription = stringResource(R.string.action_save))
                    }
                    if (taskId != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete_task),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val task = uiState.task ?: return@Scaffold

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }

                // Status toggle
                item {
                    val isTaskCompleted = task.status == TaskStatus.COMPLETED
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { viewModel.toggleTaskStatus() }
                    ) {
                        Icon(
                            imageVector = if (isTaskCompleted) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.RadioButtonUnchecked
                            },
                            contentDescription = stringResource(R.string.toggle_completion),
                            tint = if (isTaskCompleted) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isTaskCompleted) stringResource(R.string.status_completed) else stringResource(R.string.status_not_completed),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isTaskCompleted) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                // Title field
                item {
                    OutlinedTextField(
                        value = task.title,
                        onValueChange = { viewModel.updateTitle(it) },
                        label = { Text(stringResource(R.string.title_label)) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(titleFocusRequester),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                }

                // Type icon row (quick list selection)
                item {
                    TypeIconRow(
                        selectedListId = task.listId,
                        lists = taskLists,
                        onSelect = { viewModel.updateList(it) }
                    )
                }

                // Due date picker (first layer - always visible)
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.due_date_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (task.dueDate != null) DateUtils.formatDueDate(LocalContext.current, task.dueDate) else stringResource(R.string.no_due_date),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (task.dueDate != null) {
                                TextButton(onClick = { viewModel.updateDueDate(null) }) {
                                    Text(stringResource(R.string.action_clear))
                                }
                            }
                        }
                    }
                }

                // Duration picker (estimated length, used by the time-block day view)
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.duration_label),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = task.durationMinutes?.let { formatDuration(it) }
                                            ?: stringResource(R.string.no_duration),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                if (task.durationMinutes != null) {
                                    TextButton(onClick = { viewModel.updateDuration(null) }) {
                                        Text(stringResource(R.string.action_clear))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(15, 30, 60, 120).forEach { minutes ->
                                FilterChip(
                                    selected = task.durationMinutes == minutes,
                                    onClick = {
                                        viewModel.updateDuration(
                                            if (task.durationMinutes == minutes) null else minutes
                                        )
                                    },
                                    label = { Text(formatDuration(minutes)) }
                                )
                            }
                        }
                    }
                }

                // Expand/collapse toggle for more options
                item {
                    TextButton(
                        onClick = { showMoreOptions = !showMoreOptions },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (showMoreOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showMoreOptions) stringResource(R.string.collapse_options) else stringResource(R.string.more_options)
                        )
                    }
                }

                // Description field with Markdown preview
                item {
                    Column {
                        // Toggle row
                        if (task.description.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                FilterChip(
                                    selected = !showDescriptionPreview,
                                    onClick = { showDescriptionPreview = false },
                                    label = { Text(stringResource(R.string.edit_text)) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                FilterChip(
                                    selected = showDescriptionPreview,
                                    onClick = { showDescriptionPreview = true },
                                    label = { Text(stringResource(R.string.preview_markdown)) }
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        if (showDescriptionPreview && task.description.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                )
                            ) {
                                MarkdownText(
                                    markdown = task.description,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = task.description,
                                onValueChange = { viewModel.updateDescription(it) },
                                label = { Text(stringResource(R.string.description_label)) },
                                minLines = 3,
                                maxLines = 6,
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default)
                            )
                        }
                    }
                }

                // Second layer: expandable options
                item {
                    AnimatedVisibility(
                        visible = showMoreOptions,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Priority picker
                            PriorityPicker(
                                selectedPriority = task.priority,
                                onPrioritySelected = { viewModel.updatePriority(it) }
                            )

                            // Repeat type selector
                            ExposedDropdownMenuBox(
                                expanded = showRepeatMenu,
                                onExpandedChange = { showRepeatMenu = it }
                            ) {
                                OutlinedTextField(
                                    value = task.repeatType.displayName(),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(stringResource(R.string.repeat_label)) },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = showRepeatMenu)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                )
                                ExposedDropdownMenu(
                                    expanded = showRepeatMenu,
                                    onDismissRequest = { showRepeatMenu = false }
                                ) {
                                    RepeatType.entries.forEach { repeatType ->
                                        DropdownMenuItem(
                                            text = { Text(repeatType.displayName()) },
                                            onClick = {
                                                viewModel.updateRepeatType(repeatType)
                                                showRepeatMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Task list selector (dropdown for full list)
                            ExposedDropdownMenuBox(
                                expanded = showListMenu,
                                onExpandedChange = { showListMenu = it }
                            ) {
                                val selectedListName = taskLists
                                    .find { it.id == task.listId }
                                    ?.name ?: stringResource(R.string.no_list)

                                OutlinedTextField(
                                    value = selectedListName,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(stringResource(R.string.task_list_label)) },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = showListMenu)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                )
                                ExposedDropdownMenu(
                                    expanded = showListMenu,
                                    onDismissRequest = { showListMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.no_list)) },
                                        onClick = {
                                            viewModel.updateList(null)
                                            showListMenu = false
                                        }
                                    )
                                    taskLists.forEach { list ->
                                        DropdownMenuItem(
                                            text = { Text(list.name) },
                                            onClick = {
                                                viewModel.updateList(list.id)
                                                showListMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Important toggle
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleImportant() },
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (task.isImportant) {
                                            Icons.Default.Star
                                        } else {
                                            Icons.Default.StarOutline
                                        },
                                        contentDescription = stringResource(R.string.toggle_important),
                                        tint = if (task.isImportant) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = stringResource(R.string.mark_as_important),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = if (task.isImportant) stringResource(R.string.important_yes) else stringResource(R.string.important_no),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Tags section
                item {
                    val currentTags by viewModel.tags.collectAsStateWithLifecycle()
                    val allTags by viewModel.allTags.collectAsStateWithLifecycle()
                    var showTagDialog by remember { mutableStateOf(false) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.tags_label),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { showTagDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.add_tag))
                        }
                    }

                    if (currentTags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            currentTags.forEach { tag ->
                                SuggestionChip(
                                    onClick = { viewModel.removeTagFromTask(tag.id) },
                                    label = { Text(tag.name) },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = Color(tag.color).copy(alpha = 0.15f)
                                    )
                                )
                            }
                        }
                    }

                    if (showTagDialog) {
                        TagPickerDialog(
                            allTags = allTags,
                            currentTags = currentTags,
                            onAddTag = { tagId -> viewModel.addTagToTask(tagId); showTagDialog = false },
                            onCreateTag = { name -> viewModel.createTag(name); showTagDialog = false },
                            onDismiss = { showTagDialog = false }
                        )
                    }
                }

                // Attachments section
                item {
                    val attachments by viewModel.attachments.collectAsStateWithLifecycle()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.attachments_label),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { attachmentLauncher.launch(arrayOf("*/*")) }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.add_attachment))
                        }
                    }

                    if (attachments.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        attachments.forEach { attachment ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when {
                                            attachment.mimeType.startsWith("image/") -> Icons.Default.Image
                                            attachment.mimeType.startsWith("audio/") -> Icons.Default.AudioFile
                                            attachment.mimeType.contains("pdf") -> Icons.Default.PictureAsPdf
                                            else -> Icons.Default.Description
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = attachment.fileName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (attachment.fileSize > 0) {
                                            Text(
                                                text = formatFileSize(attachment.fileSize),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteAttachment(attachment.id) }) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = stringResource(R.string.delete_attachment),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Estimated pomodoros
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.estimated_pomodoros),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        var pomodoroInput by remember(task.estimatedPomodoros) { mutableStateOf(task.estimatedPomodoros.toString()) }
                        OutlinedTextField(
                            value = pomodoroInput,
                            onValueChange = { newValue ->
                                pomodoroInput = newValue
                                newValue.toIntOrNull()?.let { viewModel.updateEstimatedPomodoros(it) }
                            },
                            modifier = Modifier.width(72.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                        )
                    }
                }

                // Subtasks section
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.subtasks_label),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = DayPlanSpacing.sm)
                        )
                        if (uiState.subTasks.isNotEmpty()) {
                            val completed = uiState.subTasks.count { it.isCompleted }
                            Text(
                                text = stringResource(R.string.subtask_progress, completed, uiState.subTasks.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (uiState.subTasks.isNotEmpty()) {
                    item {
                        val completed = uiState.subTasks.count { it.isCompleted }
                        val total = uiState.subTasks.size
                        LinearProgressIndicator(
                            progress = { completed.toFloat() / total },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                    }
                }

                items(
                    items = uiState.subTasks,
                    key = { it.id }
                ) { subTask ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = subTask.isCompleted,
                            onCheckedChange = { viewModel.toggleSubTask(subTask.id) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = subTask.title,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.deleteSubTask(subTask.id) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete_subtask),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Add subtask row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newSubTaskTitle,
                            onValueChange = { newSubTaskTitle = it },
                            label = { Text(stringResource(R.string.add_subtask)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newSubTaskTitle.isNotBlank()) {
                                        viewModel.addSubTask(newSubTaskTitle.trim())
                                        newSubTaskTitle = ""
                                    }
                                }
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (newSubTaskTitle.isNotBlank()) {
                                    viewModel.addSubTask(newSubTaskTitle.trim())
                                    newSubTaskTitle = ""
                                }
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_subtask))
                        }
                    }
                }

                // Start Pomodoro button
                item {
                    if (taskId != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val id = task.id
                                if (id != 0L) onNavigateToPomodoro(id)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.start_pomodoro))
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun TagPickerDialog(
    allTags: List<Tag>,
    currentTags: List<Tag>,
    onAddTag: (Long) -> Unit,
    onCreateTag: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newTagName by remember { mutableStateOf("") }
    val currentTagIds = currentTags.map { it.id }.toSet()
    val availableTags = allTags.filter { it.id !in currentTagIds }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_tag)) },
        text = {
            Column {
                // Create new tag
                OutlinedTextField(
                    value = newTagName,
                    onValueChange = { newTagName = it },
                    label = { Text(stringResource(R.string.tag_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        if (newTagName.isNotBlank()) {
                            IconButton(onClick = {
                                onCreateTag(newTagName.trim())
                                newTagName = ""
                            }) {
                                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.create_tag))
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                // Pick existing tag
                if (availableTags.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.filter_by_tag),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    availableTags.forEach { tag ->
                        SuggestionChip(
                            onClick = { onAddTag(tag.id) },
                            label = { Text(tag.name) },
                            modifier = Modifier.padding(end = 4.dp, bottom = 4.dp),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = Color(tag.color).copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> "${"%.1f".format(bytes / (1024.0 * 1024.0))} MB"
    }
}

@Composable
private fun formatDuration(minutes: Int): String {
    val h = stringResource(R.string.duration_hour_short)
    val m = stringResource(R.string.duration_minute_short)
    return when {
        minutes >= 60 && minutes % 60 == 0 -> "${minutes / 60}$h"
        minutes >= 60 -> "${minutes / 60}$h ${minutes % 60}$m"
        else -> "$minutes$m"
    }
}
