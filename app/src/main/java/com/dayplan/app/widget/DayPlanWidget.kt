package com.dayplan.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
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

class DayPlanWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context, WidgetEntryPoint::class.java
        )
        val repository = entryPoint.taskRepository()
        val today = LocalDate.now()
        val allTasks: List<Task> = repository.getAllTasks().first()
        val todayTasks = allTasks.filter { task ->
            task.dueDate == today && task.status != TaskStatus.COMPLETED && task.status != TaskStatus.CANCELLED
        }.take(5)

        val appName = context.getString(R.string.app_name)
        val noTasksText = context.getString(R.string.widget_no_tasks)
        val addTaskText = context.getString(R.string.widget_add_task)

        provideContent {
            WidgetContent(tasks = todayTasks, date = today, appName = appName, noTasksText = noTasksText, addTaskText = addTaskText, context = context)
        }
    }
}

@Composable
private fun WidgetContent(tasks: List<Task>, date: LocalDate, appName: String, noTasksText: String, addTaskText: String, context: Context) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(16.dp)
            .background(R.color.widget_bg)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Horizontal.Start,
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = appName,
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = date.format(java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.SHORT).withLocale(java.util.Locale.getDefault())),
                style = TextStyle(fontSize = 12.sp)
            )
        }

        Spacer(modifier = GlanceModifier.height(12.dp))

        if (tasks.isEmpty()) {
            Box(
                modifier = GlanceModifier.fillMaxWidth().fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = noTasksText,
                    style = TextStyle(fontSize = 14.sp)
                )
            }
        } else {
            Column(modifier = GlanceModifier.fillMaxWidth()) {
                tasks.forEach { task ->
                    TaskRow(task, context)
                    Spacer(modifier = GlanceModifier.height(4.dp))
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(12.dp))

        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(40.dp)
                .background(R.color.widget_button_bg)
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = addTaskText,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
private fun TaskRow(task: Task, context: Context) {
    Row(
        modifier = GlanceModifier.fillMaxWidth().clickable(
            actionStartActivity(
                android.content.Intent(context, MainActivity::class.java).apply {
                    putExtra("taskId", task.id)
                }
            )
        ),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        val dotColorRes = when (task.priority.name) {
            "URGENT" -> R.color.widget_priority_urgent
            "HIGH" -> R.color.widget_priority_high
            "MEDIUM" -> R.color.widget_priority_medium
            else -> R.color.widget_priority_low
        }
        Box(
            modifier = GlanceModifier
                .size(8.dp)
                .background(dotColorRes)
        ) { }
        Spacer(modifier = GlanceModifier.width(8.dp))
        Text(
            text = task.title,
            style = TextStyle(fontSize = 14.sp),
            maxLines = 1
        )
    }
}

class DayPlanWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DayPlanWidget()
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun taskRepository(): TaskRepository
}
