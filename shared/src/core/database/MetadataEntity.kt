package com.cihatakyol.learning.core.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** Generic infrastructure row that exercises Room code generation until features add their own tables. */
@Entity(tableName = "app_metadata")
data class MetadataEntity(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAt: Long,
)
