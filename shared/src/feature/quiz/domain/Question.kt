package com.cihatakyol.learning.feature.quiz.domain

data class QuestionSet(
    val version: String?,
    val questions: List<Question>,
)

data class Question(
    val id: String,
    val type: QuestionType,
    val prompt: String,
    val codeText: String?,
    val codeLanguage: String?,
    val explanation: String?,
    val options: List<QuestionOption>,
)

data class QuestionOption(
    val id: String,
    val label: String,
    val isCorrect: Boolean,
)

enum class QuestionType {
    SingleChoice,
    TrueFalse,
    MultiSelect,
}
