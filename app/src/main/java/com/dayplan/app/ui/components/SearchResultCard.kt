package com.dayplan.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.ui.theme.DayPlanSpacing
import com.dayplan.app.ui.theme.taskTypeColor

/**
 * A compact single-row card for displaying search results.
 * Design: ColorBar | title + optional date | PriorityDot
 */
@Composable
fun SearchResultCard(
    task: Task,
    listColor: Long?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = task.status == TaskStatus.COMPLETED
    val barColor = taskTypeColor(listColor)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(onClick = onClick)
            .then(if (isCompleted) Modifier.alpha(0.5f) else Modifier)
            .padding(horizontal = DayPlanSpacing.md, vertical = DayPlanSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: color bar
        ColorBar(color = barColor, height = 32.dp)

        Spacer(modifier = Modifier.width(DayPlanSpacing.md))

        // Center: title + optional due date
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (task.dueDate != null) {
                Spacer(modifier = Modifier.height(2.dp))
                DateBadge(date = task.dueDate)
            }
        }

        Spacer(modifier = Modifier.width(DayPlanSpacing.sm))

        // Right: priority dot
        PriorityDot(priority = task.priority, size = 6.dp)
    }
}
