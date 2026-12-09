package com.cihatakyol.learning.feature.quiz.presentation.quiz

import com.cihatakyol.learning.feature.quiz.domain.Question

sealed interface QuizUiState {
    data object Loading : QuizUiState
    data object Empty : QuizUiState
    data object NotFound : QuizUiState

    data class Error(val message: String) : QuizUiState
    data class Results(val correctCount: Int, val total: Int) : QuizUiState

    data class InProgress(
        val questions: List<Question>,
        val index: Int,
        val selectedOptionIds: Set<String>,
        val checked: Boolean,
        val answerCorrect: Boolean?,
        val correctCount: Int,
    ) : QuizUiState {
        val currentQuestion: Question get() = questions[index]
    }
}
