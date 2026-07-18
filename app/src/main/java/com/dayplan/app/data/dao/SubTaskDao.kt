package com.dayplan.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dayplan.app.data.entity.SubTask
import kotlinx.coroutines.flow.Flow

@Dao
interface SubTaskDao {

    @Query("SELECT * FROM subtasks WHERE taskId = :taskId ORDER BY sortOrder ASC")
    fun getSubTasksForTask(taskId: Long): Flow<List<SubTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubTask(subtask: SubTask): Long

    @Update
    suspend fun updateSubTask(subtask: SubTask)

    @Delete
    suspend fun deleteSubTask(subtask: SubTask)

    @Query("UPDATE subtasks SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun toggleSubTaskCompletion(id: Long, isCompleted: Boolean)
}
