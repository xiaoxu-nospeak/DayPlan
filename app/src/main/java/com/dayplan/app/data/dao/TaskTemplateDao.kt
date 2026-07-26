package com.dayplan.app.data.dao

import androidx.room.*
import com.dayplan.app.data.entity.TaskTemplate
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskTemplateDao {
    @Query("SELECT * FROM task_templates ORDER BY createdAt DESC")
    fun getAllTemplates(): Flow<List<TaskTemplate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: TaskTemplate): Long

    @Update
    suspend fun updateTemplate(template: TaskTemplate)

    @Query("DELETE FROM task_templates WHERE id = :id")
    suspend fun deleteTemplate(id: Long)
}
