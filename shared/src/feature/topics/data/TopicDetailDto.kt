package com.cihatakyol.learning.feature.topics.data

import kotlinx.serialization.Serializable

@Serializable
data class TopicDetailDto(
    val id: String,
    val title: String,
    val description: String,
    val mastery: Double? = null,
    val coverage: CoverageDto,
    val lastStudiedAt: String? = null,
    val modules: List<ModuleDto> = emptyList(),
)

@Serializable
data class ModuleDto(
    val id: String,
    val title: String,
    val lessonCount: Int,
    val completedCount: Int,
    val mastery: Double? = null,
    val lessons: List<LessonDto> = emptyList(),
)

@Serializable
data class LessonDto(
    val id: String,
    val title: String,
    val status: String,
    val lastViewedAt: String? = null,
    val completedAt: String? = null,
)
