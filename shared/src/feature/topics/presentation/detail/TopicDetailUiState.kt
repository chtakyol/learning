package com.cihatakyol.learning.feature.topics.presentation.detail

import com.cihatakyol.learning.feature.topics.domain.TopicDetail

sealed interface TopicDetailUiState {
    data object Loading : TopicDetailUiState
    data object NotFound : TopicDetailUiState

    data class Content(val topic: TopicDetail) : TopicDetailUiState
    data class Error(val message: String) : TopicDetailUiState
}
