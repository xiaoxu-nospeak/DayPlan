package com.dayplan.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

enum class HabitFrequency {
    DAILY, WEEKLY
}

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String = "check",
    val color: Long = 0xFF4CAF50,
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val targetCount: Int = 1,
    val isActive: Boolean = true,
    val createdAt: LocalDateTime = LocalDateTime.now()
)
