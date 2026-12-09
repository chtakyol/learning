package com.cihatakyol.learning.feature.topics.data

import kotlinx.serialization.Serializable

@Serializable
data class CoverageDto(
    val completed: Int,
    val total: Int,
    val ratio: Double,
)

@Serializable
data class TopicDto(
    val id: String,
    val title: String,
    val description: String,
    val mastery: Double? = null,
    val coverage: CoverageDto,
    val lastStudiedAt: String? = null,
)
