package com.cihatakyol.learning.feature.topics.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.appErrorOrNull
import com.cihatakyol.learning.feature.topics.domain.SyncTopicsUseCase
import com.cihatakyol.learning.ui.toUserMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TopicsViewModel(
    private val syncTopics: SyncTopicsUseCase,
) : ViewModel() {

    private val refreshing = MutableStateFlow(false)
    private val refreshError = MutableStateFlow<AppError?>(null)
    private var refreshJob: Job? = null

    val uiState: StateFlow<TopicsUiState> = combine(
        syncTopics.topics,
        refreshing,
        refreshError,
    ) { topics, isRefreshing, error ->
        when {
            topics.isNotEmpty() -> TopicsUiState.Content(
                topics = topics,
                isRefreshing = isRefreshing,
                refreshErrorMessage = error?.toUserMessage(),
            )

            isRefreshing -> TopicsUiState.Loading
            error != null -> TopicsUiState.Error(error.toUserMessage())
            else -> TopicsUiState.Empty
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TopicsUiState.Loading,
    )

    init {
        retry()
    }

    fun retry() {
        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {
            refreshing.value = true
            val result = syncTopics.refresh()
            refreshError.value = result.appErrorOrNull()
            refreshing.value = false
        }
    }
}
