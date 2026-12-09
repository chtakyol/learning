package com.cihatakyol.learning.feature.topics.data

import kotlinx.serialization.Serializable

@Serializable
data class LessonDetailDto(
    val id: String,
    val title: String,
    val contentMd: String = "",
    val topic: LessonRefDto,
    val module: LessonRefDto,
    val questionCount: Int = 0,
    val progress: LessonProgressDto? = null,
    val status: String,
)

@Serializable
data class LessonRefDto(
    val id: String,
    val title: String,
)

@Serializable
data class LessonProgressDto(
    val lastViewedAt: String? = null,
    val completedAt: String? = null,
)
