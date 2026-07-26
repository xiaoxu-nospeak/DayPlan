package com.dayplan.app.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.dayplan.app.data.AppDatabase
import com.dayplan.app.data.dao.AttachmentDao
import com.dayplan.app.data.dao.HabitDao
import com.dayplan.app.data.dao.PomodoroDao
import com.dayplan.app.data.dao.SubTaskDao
import com.dayplan.app.data.dao.TagDao
import com.dayplan.app.data.dao.TaskDao
import com.dayplan.app.data.dao.TaskListDao
import com.dayplan.app.data.dao.TaskTemplateDao
import com.dayplan.app.data.migration.MIGRATION_2_3
import com.dayplan.app.data.migration.MIGRATION_3_4
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "dayplan_database"
        )
            // Migrations preserve user data on schema changes.
            // fallbackToDestructiveMigration remains as a last-resort safety net.
            .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideTaskDao(database: AppDatabase): TaskDao {
        return database.taskDao()
    }

    @Provides
    @Singleton
    fun provideTaskListDao(database: AppDatabase): TaskListDao {
        return database.taskListDao()
    }

    @Provides
    @Singleton
    fun provideSubTaskDao(database: AppDatabase): SubTaskDao {
        return database.subTaskDao()
    }

    @Provides
    @Singleton
    fun providePomodoroDao(database: AppDatabase): PomodoroDao {
        return database.pomodoroDao()
    }

    @Provides
    @Singleton
    fun provideTagDao(database: AppDatabase): TagDao {
        return database.tagDao()
    }

    @Provides
    @Singleton
    fun provideAttachmentDao(database: AppDatabase): AttachmentDao {
        return database.attachmentDao()
    }

    @Provides
    @Singleton
    fun provideTaskTemplateDao(database: AppDatabase): TaskTemplateDao {
        return database.taskTemplateDao()
    }

    @Provides
    @Singleton
    fun provideHabitDao(database: AppDatabase): HabitDao {
        return database.habitDao()
    }

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }
}
