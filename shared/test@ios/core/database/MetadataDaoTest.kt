package com.cihatakyol.learning.core.database

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class MetadataDaoTest {

    @Test
    fun upsertAndReadEntity() = runTest {
        val database = Room.inMemoryDatabaseBuilder<AppDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()

        try {
            val dao = database.metadataDao()
            val entity = MetadataEntity(key = "theme", value = "dark", updatedAt = 1L)

            dao.upsert(entity)

            assertEquals(entity, dao.find("theme"))
            assertEquals(listOf(entity), dao.observeAll().first())
        } finally {
            database.close()
        }
    }
}
