package com.cihatakyol.learning.navigation

import kotlinx.serialization.Serializable

@Serializable
data class QuizRoute(
    val topicId: String,
    val lessonId: String,
)
