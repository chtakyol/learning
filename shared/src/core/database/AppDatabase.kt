package com.cihatakyol.learning.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.cihatakyol.learning.feature.topics.data.TopicDao
import com.cihatakyol.learning.feature.topics.data.TopicEntity

@Database(entities = [MetadataEntity::class, TopicEntity::class], version = 2)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun metadataDao(): MetadataDao
    abstract fun topicsDao(): TopicDao
}

/** Room generates the platform `actual` implementations. */
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
