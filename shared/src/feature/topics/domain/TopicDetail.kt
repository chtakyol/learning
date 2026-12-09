package com.cihatakyol.learning.feature.topics.domain

import kotlin.time.Instant

data class TopicDetail(
    val id: String,
    val title: String,
    val description: String,
    val mastery: Double?,
    val completed: Int,
    val total: Int,
    val ratio: Double,
    val lastStudiedAt: Instant?,
    val modules: List<TopicModule>,
)

data class TopicModule(
    val id: String,
    val title: String,
    val lessonCount: Int,
    val completedCount: Int,
    val mastery: Double?,
    val lessons: List<Lesson>,
)

data class Lesson(
    val id: String,
    val title: String,
    val status: LessonStatus,
)

enum class LessonStatus {
    NotStarted,
    Studied,
    Quizzed,
    NeedsReview,
}
