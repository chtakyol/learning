package com.cihatakyol.learning.core.database

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

/** Seam that supplies the platform-specific database location. */
interface DatabaseFactory {
    fun create(): AppDatabase
}

/** Shared construction with the bundled SQLite driver. */
internal fun createRoomDatabase(path: String): AppDatabase =
    Room.databaseBuilder<AppDatabase>(name = path)
        .setDriver(BundledSQLiteDriver())
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
