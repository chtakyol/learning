package com.cihatakyol.learning.core.database

import android.content.Context

class AndroidDatabaseFactory(context: Context) : DatabaseFactory {
    private val databasePath = context.applicationContext
        .getDatabasePath(DATABASE_NAME)
        .absolutePath

    override fun create(): AppDatabase = createRoomDatabase(databasePath)

    private companion object {
        const val DATABASE_NAME = "learning.db"
    }
}
