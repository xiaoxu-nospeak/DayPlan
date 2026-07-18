package com.dayplan.app.data.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Delete
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime

data class TaskStatusCount(
    val status: TaskStatus,
    val count: Int
)

data class PomodoroStat(
    @Embedded val task: Task,
    val totalSessions: Int,
    val totalDuration: Long
)

data class SubTaskProgress(
    val taskId: Long,
    val total: Int,
    val completed: Int
)

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY sortOrder ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE listId = :listId ORDER BY sortOrder ASC, createdAt DESC")
    fun getTasksByListId(listId: Long): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    fun getTaskById(id: Long): Flow<Task?>

    @Query("SELECT * FROM tasks WHERE status = :status ORDER BY sortOrder ASC, createdAt DESC")
    fun getTasksByStatus(status: TaskStatus): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE dueDate = :date ORDER BY dueTime ASC")
    fun getTasksByDueDate(date: LocalDate): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE priority = :priority ORDER BY sortOrder ASC, createdAt DESC")
    fun getTasksByPriority(priority: Priority): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE dueDate < :today AND status != 'COMPLETED' AND status != 'CANCELLED' ORDER BY dueDate ASC")
    fun getOverdueTasks(today: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE dueDate = :today ORDER BY dueTime ASC")
    fun getTodayTasks(today: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE isImportant = 1 AND status != 'COMPLETED' AND status != 'CANCELLED' ORDER BY sortOrder ASC, createdAt DESC")
    fun getImportantTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE title LIKE '%' || :query || '%' ESCAPE '!' OR description LIKE '%' || :query || '%' ESCAPE '!' ORDER BY sortOrder ASC, createdAt DESC")
    fun searchTasks(query: String): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("UPDATE tasks SET status = :status, completedAt = :completedAt, updatedAt = :now WHERE id = :id")
    suspend fun updateTaskStatus(
        id: Long,
        status: TaskStatus,
        completedAt: LocalDateTime?,
        now: LocalDateTime = LocalDateTime.now()
    )

    @Query("UPDATE tasks SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateTaskSortOrder(id: Long, sortOrder: Int)

    @Query("UPDATE tasks SET completedPomodoros = completedPomodoros + 1 WHERE id = :taskId")
    suspend fun incrementPomodoroCount(taskId: Long)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("SELECT COUNT(*) FROM tasks")
    fun getTaskCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE status = 'COMPLETED'")
    fun getCompletedTaskCount(): Flow<Int>

    @Query("SELECT status, COUNT(*) as count FROM tasks GROUP BY status")
    fun getTasksCountByStatus(): Flow<List<TaskStatusCount>>

    @Query("SELECT * FROM tasks WHERE completedAt IS NOT NULL AND completedAt BETWEEN :start AND :end ORDER BY completedAt DESC")
    fun getTasksCompletedInDateRange(start: String, end: String): Flow<List<Task>>

    @Query(
        """
        SELECT t.*, COUNT(ps.id) as totalSessions, COALESCE(SUM(ps.duration), 0) as totalDuration
        FROM tasks t
        LEFT JOIN pomodoro_sessions ps ON t.id = ps.taskId AND ps.startTime BETWEEN :start AND :end
        GROUP BY t.id
        HAVING totalSessions > 0
        ORDER BY totalDuration DESC
        """
    )
    fun getPomodoroStatsForDateRange(start: Long, end: Long): Flow<List<PomodoroStat>>

    @Query("""
        SELECT t.id as taskId, 
               COUNT(st.id) as total, 
               SUM(CASE WHEN st.isCompleted = 1 THEN 1 ELSE 0 END) as completed
        FROM tasks t
        INNER JOIN subtasks st ON t.id = st.taskId
        GROUP BY t.id
    """)
    fun getAllSubTaskProgress(): Flow<List<SubTaskProgress>>

    @Transaction
    suspend fun toggleTaskComplete(taskId: Long) {
        val task = getTaskByIdOnce(taskId) ?: return
        val newStatus = if (task.status == TaskStatus.COMPLETED) TaskStatus.PENDING else TaskStatus.COMPLETED
        val now = LocalDateTime.now().toString()
        updateTaskStatusAndCompletedAt(taskId, newStatus, if (newStatus == TaskStatus.COMPLETED) now else null, now)
    }

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskByIdOnce(taskId: Long): Task?

    @Query("UPDATE tasks SET status = :status, completedAt = :completedAt, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateTaskStatusAndCompletedAt(id: Long, status: TaskStatus, completedAt: String?, updatedAt: String)
}
