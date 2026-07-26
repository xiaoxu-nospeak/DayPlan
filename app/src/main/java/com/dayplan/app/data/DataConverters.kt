package com.dayplan.app.data

import androidx.room.TypeConverter
import com.dayplan.app.data.entity.HabitFrequency
import java.time.LocalDate
import java.time.LocalDateTime

class DataConverters {

    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? {
        return value?.let {
            try { LocalDate.parse(it) } catch (_: Exception) { null }
        }
    }

    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? {
        return value?.let {
            try { LocalDateTime.parse(it) } catch (_: Exception) { null }
        }
    }

    @TypeConverter
    fun fromPriority(value: com.dayplan.app.data.entity.Priority): String {
        return value.name
    }

    @TypeConverter
    fun toPriority(value: String): com.dayplan.app.data.entity.Priority =
        try { com.dayplan.app.data.entity.Priority.valueOf(value) } catch (_: Exception) { com.dayplan.app.data.entity.Priority.MEDIUM }

    @TypeConverter
    fun fromTaskStatus(value: com.dayplan.app.data.entity.TaskStatus): String {
        return value.name
    }

    @TypeConverter
    fun toTaskStatus(value: String): com.dayplan.app.data.entity.TaskStatus =
        try { com.dayplan.app.data.entity.TaskStatus.valueOf(value) } catch (_: Exception) { com.dayplan.app.data.entity.TaskStatus.PENDING }

    @TypeConverter
    fun fromRepeatType(value: com.dayplan.app.data.entity.RepeatType): String {
        return value.name
    }

    @TypeConverter
    fun toRepeatType(value: String): com.dayplan.app.data.entity.RepeatType =
        try { com.dayplan.app.data.entity.RepeatType.valueOf(value) } catch (_: Exception) { com.dayplan.app.data.entity.RepeatType.NONE }

    @TypeConverter
    fun fromHabitFrequency(value: HabitFrequency?): String? = value?.name

    @TypeConverter
    fun toHabitFrequency(value: String?): HabitFrequency? = value?.let {
        try { HabitFrequency.valueOf(it) } catch (_: Exception) { HabitFrequency.DAILY }
    }
}
