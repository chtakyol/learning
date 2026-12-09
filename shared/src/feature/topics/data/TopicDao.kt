package com.cihatakyol.learning.feature.topics.data

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics ORDER BY sortIndex ASC")
    fun observeAll(): Flow<List<TopicEntity>>

    @Upsert
    suspend fun upsertAll(topics: List<TopicEntity>)

    @Query("DELETE FROM topics")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(topics: List<TopicEntity>) {
        clear()
        upsertAll(topics)
    }
}
