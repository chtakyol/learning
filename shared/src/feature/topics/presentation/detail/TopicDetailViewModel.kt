package com.cihatakyol.learning.feature.topics.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.toAppError
import com.cihatakyol.learning.feature.topics.domain.TopicDetail
import com.cihatakyol.learning.feature.topics.domain.TopicsRepository
import com.cihatakyol.learning.ui.toUserMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TopicDetailViewModel(
    private val topicId: String,
    private val repository: TopicsRepository,
) : ViewModel() {

    private val loading = MutableStateFlow(false)
    private val result = MutableStateFlow<Result<TopicDetail>?>(null)
    private var loadJob: Job? = null

    val uiState: StateFlow<TopicDetailUiState> = combine(loading, result) { isLoading, outcome ->
        when {
            isLoading -> TopicDetailUiState.Loading
            outcome == null -> TopicDetailUiState.Loading
            outcome.isSuccess -> TopicDetailUiState.Content(outcome.getOrThrow())

            else -> {
                val error = outcome.exceptionOrNull()!!.toAppError()
                if (error is AppError.Http && error.code == 404) {
                    TopicDetailUiState.NotFound
                } else {
                    TopicDetailUiState.Error(error.toUserMessage())
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TopicDetailUiState.Loading,
    )

    init {
        retry()
    }

    fun retry() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            loading.value = true
            try {
                result.value = repository.getTopic(topicId)
            } finally {
                loading.value = false
            }
        }
    }
}
