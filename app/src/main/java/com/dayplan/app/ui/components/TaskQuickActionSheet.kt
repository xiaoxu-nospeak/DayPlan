package com.dayplan.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dayplan.app.R
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskList
import com.dayplan.app.ui.theme.priorityColor
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskQuickActionSheet(
    task: Task,
    taskLists: List<TaskList>,
    onDismiss: () -> Unit,
    onScheduleToDate: (LocalDate) -> Unit,
    onChangePriority: (Priority) -> Unit,
    onMoveToList: (Long?) -> Unit,
    onComplete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    val today = LocalDate.now()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            // Task title header
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Row 1: Date quick select
            Text(
                text = stringResource(R.string.quick_action_schedule),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickDateChip(
                    label = stringResource(R.string.quick_date_today),
                    isSelected = task.dueDate == today,
                    onClick = { onScheduleToDate(today) }
                )
                QuickDateChip(
                    label = stringResource(R.string.quick_date_tomorrow),
                    isSelected = task.dueDate == today.plusDays(1),
                    onClick = { onScheduleToDate(today.plusDays(1)) }
                )
                QuickDateChip(
                    label = stringResource(R.string.quick_date_next_week),
                    isSelected = task.dueDate == today.plusDays(7),
                    onClick = { onScheduleToDate(today.plusDays(7)) }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Row 2: Priority quick select
            Text(
                text = stringResource(R.string.quick_action_priority),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PriorityDot(
                    priority = Priority.LOW,
                    isSelected = task.priority == Priority.LOW,
                    onClick = { onChangePriority(Priority.LOW) }
                )
                PriorityDot(
                    priority = Priority.MEDIUM,
                    isSelected = task.priority == Priority.MEDIUM,
                    onClick = { onChangePriority(Priority.MEDIUM) }
                )
                PriorityDot(
                    priority = Priority.HIGH,
                    isSelected = task.priority == Priority.HIGH,
                    onClick = { onChangePriority(Priority.HIGH) }
                )
                PriorityDot(
                    priority = Priority.URGENT,
                    isSelected = task.priority == Priority.URGENT,
                    onClick = { onChangePriority(Priority.URGENT) }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Row 3: Move to list
            if (taskLists.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.quick_action_move_to),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(taskLists) { list ->
                        FilterChip(
                            selected = task.listId == list.id,
                            onClick = { onMoveToList(list.id) },
                            label = { Text(list.name, maxLines = 1) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Bottom: Complete button
            FilledTonalButton(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.quick_action_complete))
            }
        }
    }
}

@Composable
private fun QuickDateChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(label) }
    )
}

@Composable
private fun PriorityDot(
    priority: Priority,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val color = priorityColor(priority.name.lowercase())
    Box(
        modifier = Modifier
            .size(if (isSelected) 36.dp else 28.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = if (isSelected) 1f else 0.3f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
