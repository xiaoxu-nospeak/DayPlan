package com.dayplan.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.ui.theme.priorityColor
import com.dayplan.app.util.DateUtils
import java.time.LocalDate

/**
 * Atomic visual components extracted from ExpandableTaskCard for reuse
 * across Search, Templates, and other screens.
 */

/**
 * A small circle colored by priority level.
 */
@Composable
fun PriorityDot(
    priority: Priority,
    size: Dp = 6.dp,
    modifier: Modifier = Modifier
) {
    val color = priorityColor(priority.name.lowercase())
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}

/**
 * A vertical color bar used as a visual indicator on the left edge of cards.
 */
@Composable
fun ColorBar(
    color: Color,
    height: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(3.dp)
            .height(height)
            .clip(RoundedCornerShape(2.dp))
            .background(color)
    )
}

/**
 * A row of small dots representing subtask completion progress.
 * Shows at most 5 dots; if total > 5, appends a "+N" label.
 */
@Composable
fun SubTaskDots(
    total: Int,
    completed: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    if (total <= 0) return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total.coerceAtMost(5)) { index ->
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(
                        if (index < completed) color
                        else MaterialTheme.colorScheme.outlineVariant
                    )
            )
        }
        if (total > 5) {
            Text(
                text = "+${total - 5}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * A small text badge showing a relative date label (today/tomorrow/MM-dd).
 */
@Composable
fun DateBadge(
    date: LocalDate?,
    modifier: Modifier = Modifier
) {
    if (date == null) return
    val context = LocalContext.current
    val text = DateUtils.formatDueDate(context, date)
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}
