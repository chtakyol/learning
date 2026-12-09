package com.cihatakyol.learning.feature.topics.presentation.lesson

import com.cihatakyol.learning.feature.topics.domain.LessonDetail

sealed interface LessonDetailUiState {
    data object Loading : LessonDetailUiState
    data object NotFound : LessonDetailUiState

    data class Content(val lesson: LessonDetail) : LessonDetailUiState
    data class Error(val message: String) : LessonDetailUiState
}
