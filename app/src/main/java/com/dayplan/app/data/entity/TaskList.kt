package com.dayplan.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_lists")
data class TaskList(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String = "list",
    val color: Long = 0xFF4285F4, // Material Blue
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
