package com.cihatakyol.learning.feature.quiz.data

import kotlinx.serialization.Serializable

@Serializable
data class QuestionSetDto(
    val version: String? = null,
    val questions: List<QuestionDto> = emptyList(),
)

@Serializable
data class QuestionDto(
    val id: String,
    val topicId: String,
    val moduleId: String,
    val lessonId: String,
    val type: String,
    val prompt: String,
    val codeText: String? = null,
    val codeLanguage: String? = null,
    val explanation: String? = null,
    val source: String? = null,
    val sortOrder: Int = 0,
    val options: List<QuestionOptionDto> = emptyList(),
)

@Serializable
data class QuestionOptionDto(
    val id: String,
    val label: String,
    val isCorrect: Boolean = false,
    val sortOrder: Int = 0,
    val explanation: String? = null,
)
