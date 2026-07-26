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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Snooze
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayplan.app.R
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.ui.theme.DayPlanSpacing
import com.dayplan.app.ui.theme.priorityBarWidth
import com.dayplan.app.ui.theme.taskTypeColor
import com.dayplan.app.ui.theme.taskTypeIcon
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskItem(
    task: Task,
    onToggleComplete: (Task) -> Unit,
    onClick: (Task) -> Unit,
    onPostpone: ((Task) -> Unit)? = null,
    listName: String? = null,
    listColor: Long? = null,
    listIcon: String? = null,
    subTaskTotal: Int = 0,
    subTaskCompleted: Int = 0,
    isDragging: Boolean = false,
    isCompact: Boolean = false,
    dragHandleModifier: Modifier = Modifier,
    modifier: Modifier = Modifier
) {
    val isCompleted = task.status == TaskStatus.COMPLETED

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.EndToStart -> {
                    onToggleComplete(task)
                    true
                }
                SwipeToDismissBoxValue.StartToEnd -> {
                    onPostpone?.invoke(task)
                    onPostpone != null
                }
                else -> false
            }
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.4f }
    )

    LaunchedEffect(task.status) {
        dismissState.reset()
    }

    val barColor = taskTypeColor(listColor)
    val barWidth = priorityBarWidth(task.priority)
    val typeIcon = taskTypeIcon(listIcon)

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = onPostpone != null,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val color by animateColorAsState(
                targetValue = when (direction) {
                    SwipeToDismissBoxValue.EndToStart -> Color(0xFF3F7451).copy(alpha = 0.3f)
                    SwipeToDismissBoxValue.StartToEnd -> Color(0xFFA38241).copy(alpha = 0.3f)
                    else -> Color.Transparent
                },
                label = "swipe_color"
            )

            Box(
                Modifier
                    .fillMaxSize()
                    .background(color, RoundedCornerShape(12.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = if (direction == SwipeToDismissBoxValue.StartToEnd) {
                    Alignment.CenterStart
                } else {
                    Alignment.CenterEnd
                }
            ) {
                if (direction == SwipeToDismissBoxValue.StartToEnd) {
                    Icon(
                        Icons.Default.Snooze,
                        contentDescription = null,
                        tint = Color(0xFFA38241)
                    )
                } else {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = stringResource(R.string.complete_task),
                        tint = Color(0xFF3F7451)
                    )
                }
            }
        }
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .then(
                    if (isDragging) {
                        Modifier
                            .scale(1.05f)
                            .alpha(0.85f)
                    } else {
                        Modifier
                    }
                )
                .semantics {
                    val statusText = if (isCompleted) "completed" else "pending"
                    val priorityText = task.priority.name.lowercase()
                    stateDescription = "$statusText, $priorityText priority"
                }
                .clickable { onClick(task) },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = when {
                    isDragging -> 8.dp
                    isCompleted -> 0.dp
                    else -> 2.dp
                },
                pressedElevation = if (isCompleted) 0.dp else 4.dp
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(
                        when {
                            isCompact -> 48.dp
                            subTaskTotal > 0 && !isCompleted -> 80.dp
                            else -> 64.dp
                        }
                    )
                    .then(
                        if (isCompleted) Modifier.alpha(0.5f)
                        else Modifier
                    )
            ) {
                // Priority color bar (width by priority, color by list type)
                Box(
                    modifier = Modifier
                        .width(barWidth)
                        .fillMaxHeight()
                        .background(
                            if (isCompleted) MaterialTheme.colorScheme.outlineVariant
                            else barColor
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DayPlanSpacing.md, vertical = DayPlanSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Type icon (hidden in compact mode)
                    if (!isCompact) {
                        Icon(
                            imageVector = typeIcon,
                            contentDescription = null,
                            tint = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else barColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(DayPlanSpacing.md))
                    }

                    // Task content
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Subtitle and subtask progress (hidden in compact mode)
                        if (!isCompact) {
                            // Subtitle: list name + priority label
                            val priorityLabel = when (task.priority) {
                                Priority.LOW -> stringResource(R.string.priority_low)
                                Priority.MEDIUM -> stringResource(R.string.priority_medium)
                                Priority.HIGH -> stringResource(R.string.priority_high)
                                Priority.URGENT -> stringResource(R.string.priority_urgent)
                            }
                            val subtitle = if (listName != null) {
                                "$listName \u00b7 $priorityLabel"
                            } else {
                                priorityLabel
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Subtask progress
                            if (subTaskTotal > 0 && !isCompleted) {
                                Spacer(modifier = Modifier.height(DayPlanSpacing.xs))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(DayPlanSpacing.sm)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { subTaskCompleted.toFloat() / subTaskTotal },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(3.dp),
                                        color = barColor,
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
                    }

                    Spacer(modifier = Modifier.width(DayPlanSpacing.sm))

                    // Due time
                    task.dueTime?.let { dueTime ->
                        Text(
                            text = dueTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(DayPlanSpacing.sm))
                    }

                    // Drag handle (always visible)
                    Icon(
                        imageVector = Icons.Default.DragHandle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .size(16.dp)
                            .then(dragHandleModifier)
                    )
                }
            }
        }
    }
}
