package com.dayplan.app.data.repository

import android.util.Log
import com.dayplan.app.data.dao.AttachmentDao
import com.dayplan.app.data.entity.Attachment
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttachmentRepository @Inject constructor(
    private val attachmentDao: AttachmentDao
) {
    companion object {
        private const val TAG = "AttachmentRepository"
    }

    fun getAttachmentsForTask(taskId: Long): Flow<List<Attachment>> =
        attachmentDao.getAttachmentsForTask(taskId)

    suspend fun insertAttachment(attachment: Attachment): Long = try {
        attachmentDao.insertAttachment(attachment)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to insert attachment", e)
        -1L
    }

    suspend fun deleteAttachment(id: Long) = try {
        attachmentDao.deleteAttachment(id)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to delete attachment", e)
    }
}
