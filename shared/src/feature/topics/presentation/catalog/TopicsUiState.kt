package com.cihatakyol.learning.feature.topics.presentation.catalog

import com.cihatakyol.learning.feature.topics.domain.Topic

sealed interface TopicsUiState {
    data object Loading : TopicsUiState
    data object Empty : TopicsUiState

    data class Content(
        val topics: List<Topic>,
        val isRefreshing: Boolean,
        val refreshErrorMessage: String?,
    ) : TopicsUiState

    data class Error(val message: String) : TopicsUiState
}
