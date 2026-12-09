package com.cihatakyol.learning.feature.topics.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val mastery: Double?,
    val coverageCompleted: Int,
    val coverageTotal: Int,
    val coverageRatio: Double,
    val lastStudiedAtEpochMillis: Long?,
    val sortIndex: Int,
)
