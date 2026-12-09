package com.cihatakyol.learning.feature.topics.domain

import kotlin.time.Instant

data class LessonDetail(
    val id: String,
    val title: String,
    val contentMd: String,
    val topicId: String,
    val topicTitle: String,
    val moduleId: String,
    val moduleTitle: String,
    val questionCount: Int,
    val status: LessonStatus,
    val lastViewedAt: Instant?,
    val completedAt: Instant?,
)
