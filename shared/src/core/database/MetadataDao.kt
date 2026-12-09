package com.cihatakyol.learning.core.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MetadataDao {
    @Query("SELECT * FROM app_metadata WHERE key = :key")
    suspend fun find(key: String): MetadataEntity?

    @Query("SELECT * FROM app_metadata ORDER BY key")
    fun observeAll(): Flow<List<MetadataEntity>>

    @Upsert
    suspend fun upsert(entity: MetadataEntity)

    @Query("DELETE FROM app_metadata")
    suspend fun clear()
}
