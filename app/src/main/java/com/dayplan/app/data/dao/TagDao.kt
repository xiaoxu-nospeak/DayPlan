package com.dayplan.app.data.dao

import androidx.room.*
import com.dayplan.app.data.entity.Tag
import com.dayplan.app.data.entity.TaskTag
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun getAllTags(): Flow<List<Tag>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: Tag): Long

    @Update
    suspend fun updateTag(tag: Tag)

    @Query("DELETE FROM tags WHERE id = :tagId")
    suspend fun deleteTag(tagId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTaskTag(taskTag: TaskTag)

    @Query("DELETE FROM task_tags WHERE taskId = :taskId AND tagId = :tagId")
    suspend fun removeTaskTag(taskId: Long, tagId: Long)

    @Query("SELECT t.* FROM tags t INNER JOIN task_tags tt ON t.id = tt.tagId WHERE tt.taskId = :taskId")
    fun getTagsForTask(taskId: Long): Flow<List<Tag>>

    @Query("SELECT tt.taskId, t.* FROM tags t INNER JOIN task_tags tt ON t.id = tt.tagId WHERE tt.taskId IN (:taskIds)")
    fun getTagsForTasks(taskIds: List<Long>): Flow<List<TagWithTaskIds>>

    @Query("SELECT tt.taskId, t.* FROM tags t INNER JOIN task_tags tt ON t.id = tt.tagId")
    fun getAllTagAssociations(): Flow<List<TagWithTaskIds>>
}

data class TagWithTaskIds(
    val taskId: Long,
    @Embedded val tag: Tag
)
