package com.dayplan.app.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dayplan.app.data.dao.PomodoroDao
import com.dayplan.app.data.dao.SubTaskDao
import com.dayplan.app.data.dao.TaskDao
import com.dayplan.app.data.dao.TaskListDao
import com.dayplan.app.data.entity.PomodoroSession
import com.dayplan.app.data.entity.SubTask
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.entity.TaskList

@Database(
    entities = [
        Task::class,
        TaskList::class,
        SubTask::class,
        PomodoroSession::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(DataConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun taskListDao(): TaskListDao
    abstract fun subTaskDao(): SubTaskDao
    abstract fun pomodoroDao(): PomodoroDao
}
