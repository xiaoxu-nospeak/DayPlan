package com.dayplan.app.data.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migration from schema version 2 to 3.
 *
 * Adds the [durationMinutes] column to the tasks table to support the
 * time-block day view. The column is nullable: null means the user has not
 * set an estimated duration for the task.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE tasks ADD COLUMN durationMinutes INTEGER DEFAULT NULL")
    }
}

/**
 * Migration from schema version 3 to 4.
 *
 * Adds [targetCount] and [isActive] columns to the habits table to support
 * daily goal tracking and soft-archive functionality.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE habits ADD COLUMN targetCount INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE habits ADD COLUMN isActive INTEGER NOT NULL DEFAULT 1")
    }
}
