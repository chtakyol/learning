package com.cihatakyol.learning.core.database

import com.cihatakyol.learning.core.platform.applicationDocumentsDirectory

class IosDatabaseFactory : DatabaseFactory {
    private val databasePath = applicationDocumentsDirectory() + "/learning.db"

    override fun create(): AppDatabase = createRoomDatabase(databasePath)
}
