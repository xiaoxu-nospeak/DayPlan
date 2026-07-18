package com.dayplan.app.service

import android.content.Context
import com.dayplan.app.R
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.RepeatType
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskList
import com.dayplan.app.data.entity.TaskStatus
import com.dayplan.app.data.entity.SubTask
import com.dayplan.app.data.repository.TaskRepository
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataExporter @Inject constructor(
    private val repository: TaskRepository
) {

    suspend fun exportToJson(): String {
        val tasks = repository.getAllTasks().first()
        val lists = repository.getAllLists().first()

        val root = JSONObject()
        root.put("version", 1)

        val listsArray = JSONArray()
        for (list in lists) {
            listsArray.put(JSONObject().apply {
                put("id", list.id)
                put("name", list.name)
                put("icon", list.icon)
                put("color", list.color)
                put("sortOrder", list.sortOrder)
                put("createdAt", list.createdAt)
            })
        }
        root.put("lists", listsArray)

        val tasksArray = JSONArray()
        for (task in tasks) {
            val subtasks = repository.getSubTasksForTask(task.id).first()
            tasksArray.put(JSONObject().apply {
                put("title", task.title)
                put("description", task.description)
                put("dueDate", task.dueDate?.toString())
                put("dueTime", task.dueTime?.toString())
                put("priority", task.priority.name)
                put("status", task.status.name)
                put("repeatType", task.repeatType.name)
                put("isImportant", task.isImportant)
                put("estimatedPomodoros", task.estimatedPomodoros)
                put("completedPomodoros", task.completedPomodoros)
                put("sortOrder", task.sortOrder)
                put("createdAt", task.createdAt.toString())
                put("updatedAt", task.updatedAt.toString())
                put("completedAt", task.completedAt?.toString())
                put("listId", task.listId)

                val subtasksArray = JSONArray()
                for (st in subtasks) {
                    subtasksArray.put(JSONObject().apply {
                        put("title", st.title)
                        put("isCompleted", st.isCompleted)
                        put("sortOrder", st.sortOrder)
                    })
                }
                put("subtasks", subtasksArray)
            })
        }
        root.put("tasks", tasksArray)

        return root.toString(2)
    }

    suspend fun exportToCsv(context: Context): String {
        val tasks = repository.getAllTasks().first()
        val sb = StringBuilder()
        sb.appendLine(context.getString(R.string.csv_header) + ",listId")

        for (task in tasks) {
            sb.appendLine(buildString {
                append(escapeCsv(task.title))
                append(",${escapeCsv(task.description)}")
                append(",${task.dueDate?.toString() ?: ""}")
                append(",${task.priority.name}")
                append(",${task.status.name}")
                append(",${task.isImportant}")
                append(",${task.repeatType.name}")
                append(",${task.estimatedPomodoros}")
                append(",${task.completedPomodoros}")
                append(",${task.createdAt}")
                append(",${task.listId ?: ""}")
            })
        }
        return sb.toString()
    }

    suspend fun importFromJson(json: String): Int {
        val root = JSONObject(json)
        var count = 0

        val listIdMap = mutableMapOf<Long, Long>()
        if (root.has("lists")) {
            val listsArray = root.getJSONArray("lists")
            for (i in 0 until listsArray.length()) {
                val obj = listsArray.getJSONObject(i)
                val oldId = obj.getLong("id")
                val newList = TaskList(
                    name = obj.getString("name"),
                    icon = obj.optString("icon", "list"),
                    color = obj.optLong("color", 0xFF4285F4),
                    sortOrder = obj.optInt("sortOrder", 0),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                val newId = repository.insertList(newList)
                listIdMap[oldId] = newId
            }
        }

        if (root.has("tasks")) {
            val tasksArray = root.getJSONArray("tasks")
            for (i in 0 until tasksArray.length()) {
                val obj = tasksArray.getJSONObject(i)
                val dueDateStr = if (obj.isNull("dueDate")) null else obj.optString("dueDate")
                val dueTimeStr = if (obj.isNull("dueTime")) null else obj.optString("dueTime")
                val completedAtStr = if (obj.isNull("completedAt")) null else obj.optString("completedAt")
                val listIdOld = if (obj.has("listId")) obj.optLong("listId", -1L) else -1L
                val task = Task(
                    title = obj.getString("title"),
                    description = obj.optString("description", ""),
                    dueDate = dueDateStr?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
                    dueTime = dueTimeStr?.let { runCatching { java.time.LocalDateTime.parse(it) }.getOrNull() },
                    priority = runCatching { Priority.valueOf(obj.optString("priority", "MEDIUM")) }.getOrDefault(Priority.MEDIUM),
                    status = runCatching { TaskStatus.valueOf(obj.optString("status", "PENDING")) }.getOrDefault(TaskStatus.PENDING),
                    repeatType = runCatching { RepeatType.valueOf(obj.optString("repeatType", "NONE")) }.getOrDefault(RepeatType.NONE),
                    listId = if (listIdOld > 0) listIdMap[listIdOld] else null,
                    isImportant = obj.optBoolean("isImportant", false),
                    estimatedPomodoros = obj.optInt("estimatedPomodoros", 0),
                    completedPomodoros = obj.optInt("completedPomodoros", 0),
                    sortOrder = obj.optInt("sortOrder", 0),
                    completedAt = completedAtStr?.let { runCatching { java.time.LocalDateTime.parse(it) }.getOrNull() }
                )
                val taskId = repository.insertTask(task)

                if (taskId > 0 && obj.has("subtasks")) {
                    val subArray = obj.getJSONArray("subtasks")
                    for (j in 0 until subArray.length()) {
                        val sub = subArray.getJSONObject(j)
                        repository.insertSubTask(SubTask(
                            taskId = taskId,
                            title = sub.getString("title"),
                            isCompleted = sub.optBoolean("isCompleted", false),
                            sortOrder = sub.optInt("sortOrder", 0)
                        ))
                    }
                }
                count++
            }
        }
        return count
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
