package com.dayplan.app.data.repository

import android.util.Log
import com.dayplan.app.data.dao.PomodoroDao
import com.dayplan.app.data.dao.SubTaskDao
import com.dayplan.app.data.dao.TaskDao
import com.dayplan.app.data.dao.TaskListDao
import com.dayplan.app.data.dao.PomodoroStat
import com.dayplan.app.data.dao.SubTaskProgress
import com.dayplan.app.data.dao.TaskStatusCount
import com.dayplan.app.data.entity.PomodoroSession
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.RepeatType
import com.dayplan.app.data.entity.SubTask
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskList
import com.dayplan.app.data.entity.TaskStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val taskListDao: TaskListDao,
    private val subTaskDao: SubTaskDao,
    private val pomodoroDao: PomodoroDao
) {

    companion object {
        private const val TAG = "TaskRepository"
        private const val DATE_REFRESH_INTERVAL_MS = 60_000L
    }

    // ==================== Task Operations ====================

    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    fun getTasksByListId(listId: Long): Flow<List<Task>> = taskDao.getTasksByListId(listId)

    fun getTaskById(id: Long): Flow<Task?> = taskDao.getTaskById(id)

    fun getTasksByStatus(status: TaskStatus): Flow<List<Task>> = taskDao.getTasksByStatus(status)

    fun getTasksByDueDate(date: LocalDate): Flow<List<Task>> = taskDao.getTasksByDueDate(date)

    fun getTasksByPriority(priority: Priority): Flow<List<Task>> = taskDao.getTasksByPriority(priority)

    fun getOverdueTasks(): Flow<List<Task>> = taskDao.getAllTasks().map { tasks ->
        val today = LocalDate.now()
        tasks.filter { it.status != TaskStatus.COMPLETED && it.status != TaskStatus.CANCELLED && it.dueDate != null && it.dueDate!! < today }
    }

    fun getTodayTasks(): Flow<List<Task>> = taskDao.getAllTasks().map { tasks ->
        val today = LocalDate.now()
        tasks.filter { it.dueDate == today }
    }

    fun getImportantTasks(): Flow<List<Task>> = taskDao.getImportantTasks()

    fun searchTasks(query: String): Flow<List<Task>> {
        val escaped = query.replace("!", "!!").replace("%", "!%").replace("_", "!_")
        return taskDao.searchTasks(escaped)
    }

    suspend fun insertTask(task: Task): Long {
        return try {
            taskDao.insertTask(task)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to insert task", e)
            -1L
        }
    }

    suspend fun updateTask(task: Task) {
        try {
            taskDao.updateTask(task)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update task", e)
        }
    }

    suspend fun deleteTask(task: Task) {
        try {
            taskDao.deleteTask(task)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete task", e)
        }
    }

    suspend fun deleteTaskById(taskId: Long) {
        try {
            taskDao.deleteTaskById(taskId)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete task by id: $taskId", e)
        }
    }

    suspend fun toggleTaskComplete(taskId: Long) {
        try {
            // Read the current task state before toggling
            val task = taskDao.getTaskByIdOnce(taskId) ?: return
            val isCurrentlyCompleted = task.status == TaskStatus.COMPLETED

            // Perform the toggle via DAO transaction
            taskDao.toggleTaskComplete(taskId)

            // If task was NOT completed before (now becoming completed) and has a repeat type,
            // create the next occurrence
            if (!isCurrentlyCompleted && task.repeatType != RepeatType.NONE) {
                createNextOccurrence(task)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to toggle task completion for id: $taskId", e)
        }
    }

    /**
     * Creates the next occurrence of a repeating task.
     * The new task is a copy of the original with a fresh due date, pending status,
     * and uncompleted subtasks.
     */
    suspend fun createNextOccurrence(task: Task) {
        if (task.repeatType == RepeatType.NONE) return

        val nextDueDate = calculateNextDueDate(task.dueDate ?: return, task.repeatType)

        val nextTask = task.copy(
            id = 0L, // Room will auto-generate a new ID
            status = TaskStatus.PENDING,
            completedAt = null,
            completedPomodoros = 0,
            dueDate = nextDueDate,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        try {
            val newTaskId = taskDao.insertTask(nextTask)

            // Copy subtasks as uncompleted for the new occurrence
            val subTasks = subTaskDao.getSubTasksForTask(task.id).first()
            subTasks.forEach { sub ->
                subTaskDao.insertSubTask(
                    sub.copy(
                        id = 0L,
                        taskId = newTaskId,
                        isCompleted = false
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create next occurrence for task: ${task.id}", e)
        }
    }

    /**
     * Calculates the next due date based on the repeat type.
     */
    private fun calculateNextDueDate(currentDate: LocalDate, repeatType: RepeatType): LocalDate {
        return when (repeatType) {
            RepeatType.DAILY -> currentDate.plusDays(1)
            RepeatType.WEEKLY -> currentDate.plusWeeks(1)
            RepeatType.MONTHLY -> currentDate.plusMonths(1)
            RepeatType.YEARLY -> currentDate.plusYears(1)
            RepeatType.NONE -> currentDate
        }
    }

    suspend fun incrementPomodoroCount(taskId: Long) {
        try {
            taskDao.incrementPomodoroCount(taskId)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to increment pomodoro count for id: $taskId", e)
        }
    }

    suspend fun updateTaskStatus(id: Long, status: TaskStatus, completedAt: LocalDateTime?) {
        try {
            taskDao.updateTaskStatus(id, status, completedAt)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update task status for id: $id", e)
        }
    }

    suspend fun updateTaskSortOrder(id: Long, sortOrder: Int) {
        try {
            taskDao.updateTaskSortOrder(id, sortOrder)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update task sort order for id: $id", e)
        }
    }

    fun getTaskCount(): Flow<Int> = taskDao.getTaskCount()

    fun getCompletedTaskCount(): Flow<Int> = taskDao.getCompletedTaskCount()

    fun getTasksCountByStatus(): Flow<List<TaskStatusCount>> = taskDao.getTasksCountByStatus()

    fun getTasksCompletedInDateRange(start: Long, end: Long): Flow<List<Task>> {
        val startStr = java.time.Instant.ofEpochMilli(start).atZone(java.time.ZoneId.systemDefault()).toLocalDateTime().toString()
        val endStr = java.time.Instant.ofEpochMilli(end).atZone(java.time.ZoneId.systemDefault()).toLocalDateTime().toString()
        return taskDao.getTasksCompletedInDateRange(startStr, endStr)
    }

    fun getPomodoroStatsForDateRange(start: Long, end: Long): Flow<List<PomodoroStat>> =
        taskDao.getPomodoroStatsForDateRange(start, end)

    fun getAllSubTaskProgress(): Flow<List<SubTaskProgress>> = taskDao.getAllSubTaskProgress()

    // ==================== TaskList Operations ====================

    fun getAllLists(): Flow<List<TaskList>> = taskListDao.getAllLists()

    fun getListById(id: Long): Flow<TaskList?> = taskListDao.getListById(id)

    suspend fun insertList(list: TaskList): Long {
        return try {
            taskListDao.insertList(list)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to insert list", e)
            -1L
        }
    }

    suspend fun updateList(list: TaskList) {
        try {
            taskListDao.updateList(list)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update list", e)
        }
    }

    suspend fun deleteList(list: TaskList) {
        try {
            taskListDao.deleteList(list)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete list", e)
        }
    }

    fun getTaskCountForList(listId: Long): Flow<Int> = taskListDao.getTaskCountForList(listId)

    // ==================== SubTask Operations ====================

    fun getSubTasksForTask(taskId: Long): Flow<List<SubTask>> = subTaskDao.getSubTasksForTask(taskId)

    suspend fun insertSubTask(subtask: SubTask): Long {
        return try {
            subTaskDao.insertSubTask(subtask)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to insert subtask", e)
            -1L
        }
    }

    suspend fun updateSubTask(subtask: SubTask) {
        try {
            subTaskDao.updateSubTask(subtask)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update subtask", e)
        }
    }

    suspend fun deleteSubTask(subtask: SubTask) {
        try {
            subTaskDao.deleteSubTask(subtask)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete subtask", e)
        }
    }

    suspend fun toggleSubTaskCompletion(id: Long, isCompleted: Boolean) {
        try {
            subTaskDao.toggleSubTaskCompletion(id, isCompleted)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to toggle subtask completion for id: $id", e)
        }
    }

    // ==================== Pomodoro Operations ====================

    fun getSessionsForTask(taskId: Long): Flow<List<PomodoroSession>> =
        pomodoroDao.getSessionsForTask(taskId)

    suspend fun insertSession(session: PomodoroSession): Long {
        return try {
            pomodoroDao.insertSession(session)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to insert pomodoro session", e)
            -1L
        }
    }

    fun getSessionCountForToday(): Flow<Int> = flow {
        while (true) {
            val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            emit(pomodoroDao.getSessionCountForToday(startOfDay).first())
            delay(DATE_REFRESH_INTERVAL_MS)
        }
    }

    fun getTotalFocusTimeForToday(): Flow<Long> = flow {
        while (true) {
            val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            emit(pomodoroDao.getTotalFocusTimeForToday(startOfDay).first())
            delay(DATE_REFRESH_INTERVAL_MS)
        }
    }

    fun getSessionsInDateRange(start: Long, end: Long): Flow<List<PomodoroSession>> =
        pomodoroDao.getSessionsInDateRange(start, end)
}
