package com.dayplan.app.data.repository

import android.util.Log
import com.dayplan.app.data.dao.TagDao
import com.dayplan.app.data.entity.Tag
import com.dayplan.app.data.entity.TaskTag
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TagRepository @Inject constructor(
    private val tagDao: TagDao
) {
    companion object {
        private const val TAG = "TagRepository"
    }

    fun getAllTags(): Flow<List<Tag>> = tagDao.getAllTags()

    fun getTagsForTask(taskId: Long): Flow<List<Tag>> = tagDao.getTagsForTask(taskId)

    suspend fun insertTag(tag: Tag): Long = try {
        tagDao.insertTag(tag)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to insert tag", e)
        -1L
    }

    suspend fun deleteTag(tagId: Long) = try {
        tagDao.deleteTag(tagId)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to delete tag", e)
    }

    suspend fun addTagToTask(taskId: Long, tagId: Long) = try {
        tagDao.insertTaskTag(TaskTag(taskId, tagId))
    } catch (e: Exception) {
        Log.e(TAG, "Failed to add tag to task", e)
    }

    suspend fun removeTagFromTask(taskId: Long, tagId: Long) = try {
        tagDao.removeTaskTag(taskId, tagId)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to remove tag from task", e)
    }
}
