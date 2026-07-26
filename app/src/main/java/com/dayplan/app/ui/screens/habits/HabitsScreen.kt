package com.dayplan.app.ui.screens.habits

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dayplan.app.R
import com.dayplan.app.data.entity.Habit
import com.dayplan.app.data.entity.HabitFrequency
import com.dayplan.app.ui.components.EmptyState
import com.dayplan.app.ui.components.HabitProgressRing
import com.dayplan.app.ui.theme.DayPlanSpacing
import java.time.DayOfWeek
import java.time.LocalDate

private val PRESET_COLORS: List<Long> = listOf(
    0xFFEF5350, // red
    0xFFAB47BC, // purple
    0xFF5C6BC0, // indigo
    0xFF42A5F5, // blue
    0xFF26A69A, // teal
    0xFF66BB6A, // green
    0xFFFFA726, // orange
    0xFF8D6E63  // brown
)

private val PRESET_ICONS: List<String> = listOf(
    "check",
    "fitness_center",
    "menu_book",
    "self_improvement",
    "water_drop",
    "bedtime",
    "edit_note",
    "music_note",
    "directions_run",
    "restaurant"
)

private fun habitIconVector(icon: String): ImageVector = when (icon) {
    "fitness_center" -> Icons.Default.FitnessCenter
    "menu_book" -> Icons.Default.MenuBook
    "self_improvement" -> Icons.Default.SelfImprovement
    "water_drop" -> Icons.Default.WaterDrop
    "bedtime" -> Icons.Default.Bedtime
    "edit_note" -> Icons.Default.EditNote
    "music_note" -> Icons.Default.MusicNote
    "directions_run" -> Icons.Default.DirectionsRun
    "restaurant" -> Icons.Default.Restaurant
    else -> Icons.Default.Check
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var archivedExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.habits_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_habit))
            }
        }
    ) { paddingValues ->
        if (uiState.habits.isEmpty() && uiState.archivedHabits.isEmpty()) {
            EmptyState(
                icon = Icons.Default.CheckCircleOutline,
                message = stringResource(R.string.no_habits),
                actionLabel = stringResource(R.string.add_habit),
                onAction = { showCreateDialog = true },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(
                    horizontal = DayPlanSpacing.screenHorizontal,
                    vertical = DayPlanSpacing.sm
                ),
                verticalArrangement = Arrangement.spacedBy(DayPlanSpacing.itemSpacing)
            ) {
                item {
                    WeekHeatmap(
                        weekCompletionRates = uiState.weekCompletionRates,
                        today = uiState.selectedDate,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = DayPlanSpacing.sm)
                    )
                }

                items(items = uiState.habits, key = { it.habit.id }) { habitStatus ->
                    HabitCard(
                        habitStatus = habitStatus,
                        onToggle = { viewModel.toggleCheckIn(habitStatus.habit.id) },
                        onEdit = { editingHabit = habitStatus.habit },
                        onArchive = { viewModel.archiveHabit(habitStatus.habit.id) },
                        onDelete = { viewModel.deleteHabit(habitStatus.habit.id) }
                    )
                }

                if (uiState.archivedHabits.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(DayPlanSpacing.sm))
                        ArchivedSectionHeader(
                            expanded = archivedExpanded,
                            onToggle = { archivedExpanded = !archivedExpanded }
                        )
                    }
                    item {
                        AnimatedVisibility(visible = archivedExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(DayPlanSpacing.itemSpacing)) {
                                uiState.archivedHabits.forEach { habit ->
                                    ArchivedHabitRow(
                                        habit = habit,
                                        onRestore = { viewModel.restoreHabit(habit.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateEditHabitDialog(
            initialHabit = null,
            onConfirm = { name, freq, color, icon ->
                viewModel.createHabit(name, freq, color, icon)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    editingHabit?.let { habit ->
        CreateEditHabitDialog(
            initialHabit = habit,
            onConfirm = { name, freq, color, icon ->
                viewModel.editHabit(
                    habit.copy(name = name, frequency = freq, color = color, icon = icon)
                )
                editingHabit = null
            },
            onDismiss = { editingHabit = null }
        )
    }
}

@Composable
private fun HabitCard(
    habitStatus: HabitWithStatus,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val habit = habitStatus.habit
    val habitColor = Color(habit.color)
    val target = habit.targetCount.coerceAtLeast(1)
    val progress = (habitStatus.todayCount.toFloat() / target).coerceIn(0f, 1f)
    val isChecked = habitStatus.todayCount >= target
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DayPlanSpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HabitProgressRing(
                progress = progress,
                color = habitColor,
                size = 48.dp,
                strokeWidth = 4.dp,
                isChecked = isChecked,
                onClick = onToggle
            )

            Spacer(modifier = Modifier.width(DayPlanSpacing.lg))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(DayPlanSpacing.xs))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DayPlanSpacing.sm)
                ) {
                    if (habitStatus.streak > 0) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = habitColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.habit_streak, habitStatus.streak),
                            style = MaterialTheme.typography.bodySmall,
                            color = habitColor
                        )
                    }
                    Text(
                        text = if (habit.frequency == HabitFrequency.DAILY) {
                            stringResource(R.string.habit_daily)
                        } else {
                            stringResource(R.string.habit_weekly)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.habit_today_progress, habitStatus.todayCount, target),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.edit_habit)) },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.habit_archive)) },
                        leadingIcon = { Icon(Icons.Default.Archive, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onArchive()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete_habit)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            showMenu = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekHeatmap(
    weekCompletionRates: Map<LocalDate, Float>,
    today: LocalDate,
    modifier: Modifier = Modifier
) {
    val startOfWeek = today.with(DayOfWeek.MONDAY)
    val baseColor = MaterialTheme.colorScheme.primary
    val dayLabels = (0L..6L).map { offset ->
        startOfWeek.plusDays(offset).dayOfWeek.getDisplayName(
            java.time.format.TextStyle.NARROW, java.util.Locale.getDefault()
        )
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            for (offset in 0L..6L) {
                val date = startOfWeek.plusDays(offset)
                val rate = weekCompletionRates[date] ?: 0f
                val isToday = date == today
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(baseColor.copy(alpha = 0.1f + rate * 0.9f))
                        .then(
                            if (isToday) {
                                Modifier.border(
                                    width = 1.dp,
                                    color = baseColor,
                                    shape = RoundedCornerShape(6.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                )
            }
        }
        Spacer(modifier = Modifier.height(DayPlanSpacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dayLabels.forEach { label ->
                Box(
                    modifier = Modifier.size(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ArchivedSectionHeader(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = DayPlanSpacing.cardPadding, vertical = DayPlanSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.habit_archived_section),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onToggle) {
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ArchivedHabitRow(
    habit: Habit,
    onRestore: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DayPlanSpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = habitIconVector(habit.icon),
                contentDescription = null,
                tint = Color(habit.color),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(DayPlanSpacing.md))
            Text(
                text = habit.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRestore) {
                Text(stringResource(R.string.habit_restore))
            }
        }
    }
}

@Composable
private fun CreateEditHabitDialog(
    initialHabit: Habit?,
    onConfirm: (name: String, frequency: HabitFrequency, color: Long, icon: String) -> Unit,
    onDismiss: () -> Unit
) {
    val isEdit = initialHabit != null
    var name by remember { mutableStateOf(initialHabit?.name.orEmpty()) }
    var frequency by remember { mutableStateOf(initialHabit?.frequency ?: HabitFrequency.DAILY) }
    var color by remember { mutableStateOf(initialHabit?.color ?: PRESET_COLORS.first()) }
    var icon by remember { mutableStateOf(initialHabit?.icon ?: PRESET_ICONS.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(if (isEdit) R.string.edit_habit else R.string.add_habit)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DayPlanSpacing.md)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.habit_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    stringResource(R.string.habit_frequency),
                    style = MaterialTheme.typography.labelMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(DayPlanSpacing.sm)) {
                    FilterChip(
                        selected = frequency == HabitFrequency.DAILY,
                        onClick = { frequency = HabitFrequency.DAILY },
                        label = { Text(stringResource(R.string.habit_daily)) }
                    )
                    FilterChip(
                        selected = frequency == HabitFrequency.WEEKLY,
                        onClick = { frequency = HabitFrequency.WEEKLY },
                        label = { Text(stringResource(R.string.habit_weekly)) }
                    )
                }

                Text(
                    stringResource(R.string.habit_color_label),
                    style = MaterialTheme.typography.labelMedium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(DayPlanSpacing.sm)) {
                    items(PRESET_COLORS) { preset ->
                        val selected = preset == color
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(preset))
                                .then(
                                    if (selected) {
                                        Modifier.border(
                                            width = 2.dp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            shape = CircleShape
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { color = preset },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    stringResource(R.string.habit_icon_label),
                    style = MaterialTheme.typography.labelMedium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(DayPlanSpacing.sm)) {
                    items(PRESET_ICONS) { preset ->
                        val selected = preset == icon
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { icon = preset },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = habitIconVector(preset),
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onConfirm(name.trim(), frequency, color, icon) },
                enabled = name.isNotBlank()
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}
