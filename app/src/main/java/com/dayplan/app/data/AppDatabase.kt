package com.dayplan.app.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dayplan.app.data.dao.AttachmentDao
import com.dayplan.app.data.dao.HabitDao
import com.dayplan.app.data.dao.PomodoroDao
import com.dayplan.app.data.dao.SubTaskDao
import com.dayplan.app.data.dao.TagDao
import com.dayplan.app.data.dao.TaskDao
import com.dayplan.app.data.dao.TaskListDao
import com.dayplan.app.data.dao.TaskTemplateDao
import com.dayplan.app.data.entity.Attachment
import com.dayplan.app.data.entity.Habit
import com.dayplan.app.data.entity.HabitCheckIn
import com.dayplan.app.data.entity.PomodoroSession
import com.dayplan.app.data.entity.SubTask
import com.dayplan.app.data.entity.Tag
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskList
import com.dayplan.app.data.entity.TaskTag
import com.dayplan.app.data.entity.TaskTemplate

@Database(
    entities = [
        Task::class,
        TaskList::class,
        SubTask::class,
        PomodoroSession::class,
        Tag::class,
        TaskTag::class,
        Attachment::class,
        TaskTemplate::class,
        Habit::class,
        HabitCheckIn::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(DataConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun taskListDao(): TaskListDao
    abstract fun subTaskDao(): SubTaskDao
    abstract fun pomodoroDao(): PomodoroDao
    abstract fun tagDao(): TagDao
    abstract fun attachmentDao(): AttachmentDao
    abstract fun taskTemplateDao(): TaskTemplateDao
    abstract fun habitDao(): HabitDao
}
