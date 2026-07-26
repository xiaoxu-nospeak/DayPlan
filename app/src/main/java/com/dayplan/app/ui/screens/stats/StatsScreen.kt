package com.dayplan.app.ui.screens.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dayplan.app.R
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.ui.theme.DayPlanSpacing
import com.dayplan.app.ui.theme.priorityColor
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: StatsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.statistics_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = DayPlanSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(DayPlanSpacing.lg)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                // Hero section: big number + micro cards
                HeroCard(
                    completedTasks = uiState.completedTasks,
                    previousPeriodCompleted = uiState.previousPeriodCompleted,
                    totalFocusMinutes = uiState.pomodoroStats.totalFocusMinutes,
                    streakDays = uiState.streakDays,
                    completionRate = uiState.completionRate,
                    selectedPeriod = uiState.selectedPeriod
                )
            }

            item {
                // Period selector as segmented buttons
                PeriodSegmentedSelector(
                    selectedPeriod = uiState.selectedPeriod,
                    onPeriodSelected = { viewModel.setPeriod(it) }
                )
            }

            item {
                WeeklyChartCard(weeklyCompletion = uiState.weeklyCompletion)
            }

            item {
                PriorityDistributionCard(tasksByPriority = uiState.tasksByPriority)
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HeroCard(
    completedTasks: Int,
    previousPeriodCompleted: Int,
    totalFocusMinutes: Int,
    streakDays: Int,
    completionRate: Float,
    selectedPeriod: StatsPeriod
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: big number + trend
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = when (selectedPeriod) {
                        StatsPeriod.WEEK -> stringResource(R.string.this_week)
                        StatsPeriod.MONTH -> stringResource(R.string.period_month)
                        StatsPeriod.ALL -> stringResource(R.string.period_all)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$completedTasks",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.stat_completed_tasks),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                // Trend indicator
                if (selectedPeriod != StatsPeriod.ALL && previousPeriodCompleted > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    val delta = completedTasks - previousPeriodCompleted
                    val percent = ((delta.toFloat() / previousPeriodCompleted) * 100).toInt()
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (delta >= 0) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = if (delta >= 0) Color(0xFF2E7D32) else Color(0xFFC62828),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${if (delta >= 0) "+" else ""}$percent%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (delta >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Right: 3 micro metric cards
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MicroMetric(
                    value = "${totalFocusMinutes / 60}h",
                    label = stringResource(R.string.total_focus_short),
                    icon = Icons.Default.Timer,
                    color = MaterialTheme.colorScheme.tertiary
                )
                MicroMetric(
                    value = "${streakDays}",
                    label = stringResource(R.string.day_streak_short),
                    icon = Icons.Default.LocalFireDepartment,
                    color = MaterialTheme.colorScheme.error
                )
                MicroMetric(
                    value = "${(completionRate * 100).toInt()}%",
                    label = stringResource(R.string.completion_short),
                    icon = null,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun MicroMetric(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    color: Color
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = 0.1f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeriodSegmentedSelector(
    selectedPeriod: StatsPeriod,
    onPeriodSelected: (StatsPeriod) -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth()
    ) {
        StatsPeriod.entries.forEachIndexed { index, period ->
            SegmentedButton(
                selected = period == selectedPeriod,
                onClick = { onPeriodSelected(period) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = StatsPeriod.entries.size
                )
            ) {
                Text(
                    when (period) {
                        StatsPeriod.WEEK -> stringResource(R.string.period_week)
                        StatsPeriod.MONTH -> stringResource(R.string.period_month)
                        StatsPeriod.ALL -> stringResource(R.string.period_all)
                    }
                )
            }
        }
    }
}

@Composable
private fun WeeklyChartCard(weeklyCompletion: List<DateCount>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = stringResource(R.string.this_week),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            val maxCount = weeklyCompletion.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
            val barColor = MaterialTheme.colorScheme.primary
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            val dayFormatter = DateTimeFormatter.ofPattern("EEE")

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val barCount = weeklyCompletion.size
                if (barCount == 0) return@Canvas

                val spacing = 12.dp.toPx()
                val totalSpacing = spacing * (barCount - 1)
                val barWidth = (size.width - totalSpacing) / barCount
                val chartHeight = size.height - 24.dp.toPx()

                weeklyCompletion.forEachIndexed { index, dateCount ->
                    val x = index * (barWidth + spacing)
                    val barHeight = (dateCount.count.toFloat() / maxCount) * chartHeight
                    val y = chartHeight - barHeight

                    drawRoundRect(
                        color = trackColor.copy(alpha = 0.3f),
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, chartHeight),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )

                    if (barHeight > 0f) {
                        drawRoundRect(
                            color = barColor.copy(alpha = 0.85f),
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                weeklyCompletion.forEach { dateCount ->
                    Text(
                        text = dateCount.date.format(dayFormatter),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun PriorityDistributionCard(tasksByPriority: Map<Priority, Int>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = stringResource(R.string.priority_distribution),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            val maxCount = tasksByPriority.values.maxOfOrNull { it }?.coerceAtLeast(1) ?: 1

            val priorityColors = mapOf(
                Priority.URGENT to priorityColor("urgent"),
                Priority.HIGH to priorityColor("high"),
                Priority.MEDIUM to priorityColor("medium"),
                Priority.LOW to priorityColor("low")
            )

            tasksByPriority.forEach { (priority, count) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = priority.name.lowercase()
                            .replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(72.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    val fraction = count.toFloat() / maxCount
                    val color = priorityColors[priority] ?: MaterialTheme.colorScheme.primary
                    val barTrackColor = MaterialTheme.colorScheme.surfaceVariant

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(24.dp)
                    ) {
                        drawRoundRect(
                            color = barTrackColor.copy(alpha = 0.3f),
                            topLeft = Offset.Zero,
                            size = Size(size.width, size.height),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                        drawRoundRect(
                            color = color.copy(alpha = 0.85f),
                            topLeft = Offset.Zero,
                            size = Size(size.width * fraction, size.height),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(28.dp),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}
