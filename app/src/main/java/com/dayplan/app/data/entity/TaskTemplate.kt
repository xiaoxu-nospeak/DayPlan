package com.dayplan.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "task_templates")
data class TaskTemplate(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val title: String,
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val repeatType: RepeatType = RepeatType.NONE,
    val estimatedPomodoros: Int = 0,
    val listId: Long? = null,
    val createdAt: LocalDateTime = LocalDateTime.now()
)
