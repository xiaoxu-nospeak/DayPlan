package com.dayplan.app.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskList
import com.dayplan.app.ui.theme.taskTypeColor
import com.dayplan.app.util.DateUtils
import java.time.LocalDate
import java.time.LocalTime

// Timeline configuration: the visible day runs from 06:00 to 22:00.
private const val START_HOUR = 6
private const val END_HOUR = 22
private val HOUR_HEIGHT = 60.dp
private val GUTTER_WIDTH = 48.dp
private const val DEFAULT_BLOCK_MINUTES = 30
private const val MAX_DURATION_MINUTES = (END_HOUR - START_HOUR) * 60 // 960

/**
 * Data class holding layout info for a timed task block after overlap resolution.
 */
private data class TimedBlock(
    val task: Task,
    val startMinutes: Int,
    val duration: Int,
    val column: Int,
    val totalColumns: Int
)

/**
 * A time-block day view. Timed tasks are rendered as colored blocks positioned
 * by their start time ([Task.dueTime]) with a height proportional to their
 * duration ([Task.durationMinutes]). Tasks without a time are listed in an
 * "all-day" section above the timeline.
 *
 * Overlapping tasks are laid out side-by-side in columns.
 * The timeline is vertically scrollable.
 */
@Composable
fun DayTimelineView(
    selectedDate: LocalDate,
    tasks: List<Task>,
    listMap: Map<Long, TaskList>,
    onTaskClick: (Long) -> Unit,
    onCreateAt: (LocalTime) -> Unit,
    onReschedule: (Long, LocalTime) -> Unit,
    modifier: Modifier = Modifier
) {
    val timedTasks = tasks.filter { it.dueTime != null }
    val untimedTasks = tasks.filter { it.dueTime == null }
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    var draggingId by remember { mutableStateOf<Long?>(null) }
    var dragOffsetPx by remember { mutableStateOf(0f) }

    // Bug #2 fix: clamp tasks into visible range, exclude those entirely outside
    val visibleBlocks = remember(timedTasks) {
        computeLayout(timedTasks)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Selected date header (fixed, not scrolled)
        Text(
            text = DateUtils.formatDisplayDate(LocalContext.current, selectedDate),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // All-day / unscheduled tasks (fixed, not scrolled)
        if (untimedTasks.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                untimedTasks.forEach { task ->
                    val color = taskTypeColor(task.listId?.let { listMap[it]?.color })
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(color.copy(alpha = 0.15f))
                            .clickable { onTaskClick(task.id) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(20.dp)
                                .background(color, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Bug #5 fix: scrollable timeline
        val totalHours = END_HOUR - START_HOUR
        val timelineHeight = HOUR_HEIGHT * totalHours

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Hour grid lines and labels
                Column {
                    repeat(totalHours) { index ->
                        val hour = START_HOUR + index
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(HOUR_HEIGHT)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                            Text(
                                text = "%02d:00".format(hour),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .width(GUTTER_WIDTH)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(top = 2.dp, end = 6.dp),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }

                // Tap an empty slot to create a task at that hour
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(timelineHeight)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val yDp = with(density) { offset.y.toDp() }
                                val hourIndex = (yDp / HOUR_HEIGHT).toInt()
                                    .coerceIn(0, totalHours - 1)
                                onCreateAt(LocalTime.of(START_HOUR + hourIndex, 0))
                            }
                        }
                )

                // Bug #6 fix: side-by-side layout for overlapping tasks
                visibleBlocks.forEach { block ->
                    val task = block.task
                    val startMinutes = block.startMinutes
                    val duration = block.duration
                    val topDp = HOUR_HEIGHT * ((startMinutes - START_HOUR * 60) / 60f)
                    val blockHeight = HOUR_HEIGHT * (duration / 60f)
                    val color = taskTypeColor(task.listId?.let { listMap[it]?.color })
                    val isDragging = draggingId == task.id

                    // Column-based horizontal positioning
                    val availableWidth = 220.dp
                    val columnWidth = availableWidth / block.totalColumns
                    val xOffset = GUTTER_WIDTH + 4.dp + columnWidth * block.column

                    TimeBlock(
                        task = task,
                        color = color,
                        height = blockHeight,
                        onClick = { onTaskClick(task.id) },
                        modifier = Modifier
                            .offset(x = xOffset, y = topDp)
                            .width(columnWidth - 2.dp)
                            .graphicsLayer {
                                if (isDragging) {
                                    translationY = dragOffsetPx
                                    shadowElevation = 8f
                                }
                            }
                            .pointerInput(task.id) {
                                detectDragGestures(
                                    onDragStart = {
                                        draggingId = task.id
                                        dragOffsetPx = 0f
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    onDragEnd = {
                                        val deltaMinutes = with(density) { dragOffsetPx.toDp() } / HOUR_HEIGHT * 60
                                        val snapped = (Math.round(deltaMinutes / 15f) * 15).toInt()
                                        // Bug #1 fix: clamp duration to valid range before coerceIn
                                        val safeDuration = duration.coerceIn(DEFAULT_BLOCK_MINUTES, MAX_DURATION_MINUTES)
                                        val newMinutes = (startMinutes + snapped)
                                            .coerceIn(START_HOUR * 60, END_HOUR * 60 - safeDuration)
                                        onReschedule(
                                            task.id,
                                            LocalTime.of(newMinutes / 60, newMinutes % 60)
                                        )
                                        draggingId = null
                                        dragOffsetPx = 0f
                                    },
                                    onDragCancel = {
                                        draggingId = null
                                        dragOffsetPx = 0f
                                    }
                                ) { change, dragAmount ->
                                    change.consume()
                                    dragOffsetPx += dragAmount.y
                                }
                            }
                    )
                }
            }
        }
    }
}

/**
 * Computes non-overlapping column layout for timed tasks.
 * Tasks entirely outside the visible range are clamped to the boundary.
 */
private fun computeLayout(timedTasks: List<Task>): List<TimedBlock> {
    val startBound = START_HOUR * 60
    val endBound = END_HOUR * 60

    data class Interval(val task: Task, val start: Int, val end: Int)

    // Bug #2 fix: clamp into visible range, skip zero-duration results
    val intervals = timedTasks.mapNotNull { task ->
        val rawStart = task.dueTime!!.hour * 60 + task.dueTime!!.minute
        val rawDuration = task.durationMinutes ?: DEFAULT_BLOCK_MINUTES
        val start = rawStart.coerceIn(startBound, endBound - DEFAULT_BLOCK_MINUTES)
        val duration = rawDuration.coerceIn(DEFAULT_BLOCK_MINUTES, MAX_DURATION_MINUTES)
        val end = (start + duration).coerceAtMost(endBound)
        if (end <= start) null else Interval(task, start, end)
    }.sortedWith(compareBy({ it.start }, { it.end }))

    // Greedy interval graph coloring → column assignment
    val result = mutableListOf<TimedBlock>()
    var cluster = mutableListOf<Interval>()
    var clusterEnd = Int.MIN_VALUE

    fun flushCluster() {
        if (cluster.isEmpty()) return
        val columnEnds = mutableListOf<Int>()
        val assignments = mutableListOf<Pair<Interval, Int>>()
        for (item in cluster) {
            var placed = false
            for (col in columnEnds.indices) {
                if (columnEnds[col] <= item.start) {
                    columnEnds[col] = item.end
                    assignments.add(item to col)
                    placed = true
                    break
                }
            }
            if (!placed) {
                columnEnds.add(item.end)
                assignments.add(item to columnEnds.size - 1)
            }
        }
        val totalCols = columnEnds.size
        for ((item, col) in assignments) {
            result.add(
                TimedBlock(
                    task = item.task,
                    startMinutes = item.start,
                    duration = item.end - item.start,
                    column = col,
                    totalColumns = totalCols
                )
            )
        }
        cluster = mutableListOf()
    }

    for (interval in intervals) {
        if (cluster.isNotEmpty() && interval.start >= clusterEnd) {
            flushCluster()
            clusterEnd = Int.MIN_VALUE
        }
        cluster.add(interval)
        clusterEnd = maxOf(clusterEnd, interval.end)
    }
    flushCluster()

    return result
}

@Composable
private fun TimeBlock(
    task: Task,
    color: Color,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.25f))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Column {
            Text(
                text = task.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            task.dueTime?.let {
                Text(
                    text = "%02d:%02d".format(it.hour, it.minute),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
