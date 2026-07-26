package com.dayplan.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.dayplan.app.MainActivity
import com.dayplan.app.R
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.time.LocalDate

private val taskIdKey = ActionParameters.Key<Long>("taskId")

class DayPlanWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context, WidgetEntryPoint::class.java
        )
        val repository = entryPoint.taskRepository()
        val today = LocalDate.now()
        val allTasks: List<Task> = repository.getAllTasks().first()

        val todayTasks = allTasks.filter { it.dueDate == today }
            .sortedWith(compareBy({ it.status == TaskStatus.COMPLETED }, { it.priority.ordinal }))
            .take(6)
        val completedCount = todayTasks.count { it.status == TaskStatus.COMPLETED }
        val totalCount = todayTasks.size

        val appName = context.getString(R.string.app_name)
        val addTaskText = context.getString(R.string.widget_add_task)
        val todayProgressText = context.getString(R.string.widget_today_progress, completedCount, totalCount)
        val emptyMessage = context.getString(R.string.widget_empty_message)

        provideContent {
            WidgetContent(
                tasks = todayTasks,
                date = today,
                appName = appName,
                addTaskText = addTaskText,
                todayProgressText = todayProgressText,
                emptyMessage = emptyMessage,
                completedCount = completedCount,
                totalCount = totalCount
            )
        }
    }
}

@Composable
private fun WidgetContent(
    tasks: List<Task>,
    date: LocalDate,
    appName: String,
    addTaskText: String,
    todayProgressText: String,
    emptyMessage: String,
    completedCount: Int,
    totalCount: Int
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(R.drawable.widget_background))
            .padding(16.dp)
    ) {
        // Header row: app name + date
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Horizontal.Start,
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = appName,
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ColorProvider(day = Color(0xFF1C1B1F), night = Color(0xFFE6E1E5))
                )
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = date.format(
                    java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.SHORT)
                        .withLocale(java.util.Locale.getDefault())
                ),
                style = TextStyle(
                    fontSize = 12.sp,
                    color = ColorProvider(day = Color(0xFF79747E), night = Color(0xFFCAC4D0))
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        // Progress section: "今日 X/Y" + progress bar
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = todayProgressText,
                style = TextStyle(
                    fontSize = 12.sp,
                    color = ColorProvider(day = Color(0xFF79747E), night = Color(0xFFCAC4D0))
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Progress indicator: thin bar, fully colored when all done
        if (totalCount > 0) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        if (completedCount >= totalCount) {
                            ColorProvider(day = Color(0xFF6750A4), night = Color(0xFFD0BCFF))
                        } else {
                            ColorProvider(day = Color(0xFFE6E0E9), night = Color(0xFF49454F))
                        }
                    )
            ) {}
        }

        Spacer(modifier = GlanceModifier.height(12.dp))

        // Task list or empty state
        if (tasks.isEmpty()) {
            Box(
                modifier = GlanceModifier.fillMaxWidth().fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyMessage,
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = ColorProvider(day = Color(0xFF79747E), night = Color(0xFFCAC4D0))
                    )
                )
            }
        } else {
            Column(modifier = GlanceModifier.fillMaxWidth()) {
                tasks.forEach { task ->
                    TaskRow(task)
                    Spacer(modifier = GlanceModifier.height(12.dp))
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(12.dp))

        // Add task button
        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(40.dp)
                .background(ImageProvider(R.drawable.widget_button_background))
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = addTaskText,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = ColorProvider(day = Color(0xFF6750A4), night = Color(0xFFD0BCFF))
                )
            )
        }
    }
}

@Composable
private fun TaskRow(task: Task) {
    val isCompleted = task.status == TaskStatus.COMPLETED

    Row(
        modifier = GlanceModifier.fillMaxWidth().clickable(
            actionRunCallback<OpenTaskActionCallback>(
                actionParametersOf(taskIdKey to task.id)
            )
        ),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        // Circular checkbox
        Box(
            modifier = GlanceModifier
                .size(20.dp)
                .background(
                    if (isCompleted) ImageProvider(R.drawable.widget_circle_checked)
                    else ImageProvider(R.drawable.widget_circle_unchecked)
                )
                .clickable(
                    actionRunCallback<ToggleTaskActionCallback>(
                        actionParametersOf(taskIdKey to task.id)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Text(
                    text = "✓",
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFFFFFFFF))
                    )
                )
            }
        }

        Spacer(modifier = GlanceModifier.width(10.dp))

        // Task title
        Text(
            text = task.title,
            style = TextStyle(
                fontSize = 14.sp,
                color = if (isCompleted) {
                    ColorProvider(day = Color(0xFF79747E), night = Color(0xFFCAC4D0))
                } else {
                    ColorProvider(day = Color(0xFF1C1B1F), night = Color(0xFFE6E1E5))
                }
            ),
            maxLines = 1
        )
    }
}

class DayPlanWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DayPlanWidget()
}

/**
 * Glance action callback fired when a widget task row is tapped.
 * Reads the task id from the action parameters and launches MainActivity
 * with the taskId extra so the app navigates straight to that task.
 */
class OpenTaskActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[taskIdKey] ?: return
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("taskId", taskId)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

/**
 * Glance action callback fired when the circular checkbox is tapped.
 * Toggles the task's completion state and refreshes the widget.
 */
class ToggleTaskActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[taskIdKey] ?: return
        val entryPoint = EntryPointAccessors.fromApplication(
            context, WidgetEntryPoint::class.java
        )
        entryPoint.taskRepository().toggleTaskComplete(taskId)
        DayPlanWidget().update(context, glanceId)
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun taskRepository(): TaskRepository
}
