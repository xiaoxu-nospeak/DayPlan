package com.dayplan.app.data.repository

import android.util.Log
import com.dayplan.app.data.dao.TaskTemplateDao
import com.dayplan.app.data.entity.TaskTemplate
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TemplateRepository @Inject constructor(
    private val taskTemplateDao: TaskTemplateDao
) {
    companion object {
        private const val TAG = "TemplateRepository"
    }

    fun getAllTemplates(): Flow<List<TaskTemplate>> = taskTemplateDao.getAllTemplates()

    suspend fun insertTemplate(template: TaskTemplate): Long = try {
        taskTemplateDao.insertTemplate(template)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to insert template", e)
        -1L
    }

    suspend fun deleteTemplate(id: Long) = try {
        taskTemplateDao.deleteTemplate(id)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to delete template", e)
    }
}
