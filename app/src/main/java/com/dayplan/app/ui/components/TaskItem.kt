package com.dayplan.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dayplan.app.R
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.ui.theme.DayPlanSpacing
import com.dayplan.app.ui.theme.priorityColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskItem(
    task: Task,
    onToggleComplete: (Task) -> Unit,
    onClick: (Task) -> Unit,
    listName: String? = null,
    subTaskTotal: Int = 0,
    subTaskCompleted: Int = 0,
    modifier: Modifier = Modifier
) {
    val isCompleted = task.status == TaskStatus.COMPLETED

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onToggleComplete(task)
                true
            } else {
                false
            }
        }
    )

    // Reset swipe state after toggle so the item doesn't stay visually dismissed
    LaunchedEffect(task.status) {
        dismissState.reset()
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color by animateColorAsState(
                targetValue = if (dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
                    priorityColor("low")
                } else {
                    Color.Transparent
                },
                label = "swipe_color"
            )

            Box(
                Modifier
                    .fillMaxSize()
                    .background(color)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = stringResource(R.string.complete_task),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .clickable { onClick(task) },
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (isCompleted) 0.dp else 1.dp
            )
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // Priority accent stripe
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(
                            if (isCompleted) MaterialTheme.colorScheme.outlineVariant
                            else getPriorityColor(task.priority)
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DayPlanSpacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Checkbox / Complete icon
                    Icon(
                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = if (isCompleted) stringResource(R.string.status_completed) else stringResource(R.string.status_not_completed),
                        tint = if (isCompleted) priorityColor("low") else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onToggleComplete(task) }
                    )

                    Spacer(modifier = Modifier.width(DayPlanSpacing.md))

                    // Task content
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(DayPlanSpacing.xs)
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                            color = if (isCompleted) {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(DayPlanSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            task.dueDate?.let { dueDate ->
                                Text(
                                    text = formatDate(dueDate),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            listName?.let { name ->
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (subTaskTotal > 0 && !isCompleted) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(DayPlanSpacing.sm)
                            ) {
                                LinearProgressIndicator(
                                    progress = { subTaskCompleted.toFloat() / subTaskTotal },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                )
                                Text(
                                    text = stringResource(R.string.subtask_progress_short, subTaskCompleted, subTaskTotal),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(DayPlanSpacing.sm))
                }
            }
        }
    }
}

@Composable
private fun getPriorityColor(priority: Priority): Color {
    return priorityColor(priority.name.lowercase())
}

@Composable
private fun formatDate(date: java.time.LocalDate): String {
    val pattern = stringResource(R.string.date_display_format)
    return try {
        val formatter = java.time.format.DateTimeFormatter.ofPattern(pattern)
        formatter.format(date)
    } catch (e: IllegalArgumentException) {
        // Fallback if pattern is invalid (e.g., bad translation)
        date.format(java.time.format.DateTimeFormatter.ofPattern("MMM d"))
    }
}
