package com.cihatakyol.learning.feature.topics.presentation.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.toAppError
import com.cihatakyol.learning.feature.topics.domain.LessonDetail
import com.cihatakyol.learning.feature.topics.domain.TopicsRepository
import com.cihatakyol.learning.ui.toUserMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LessonDetailViewModel(
    private val lessonId: String,
    private val repository: TopicsRepository,
) : ViewModel() {

    private val loading = MutableStateFlow(false)
    private val result = MutableStateFlow<Result<LessonDetail>?>(null)
    private var loadJob: Job? = null

    val uiState: StateFlow<LessonDetailUiState> = combine(loading, result) { isLoading, outcome ->
        when {
            isLoading -> LessonDetailUiState.Loading
            outcome == null -> LessonDetailUiState.Loading
            outcome.isSuccess -> LessonDetailUiState.Content(outcome.getOrThrow())

            else -> {
                val error = outcome.exceptionOrNull()!!.toAppError()
                if (error is AppError.Http && error.code == 404) {
                    LessonDetailUiState.NotFound
                } else {
                    LessonDetailUiState.Error(error.toUserMessage())
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LessonDetailUiState.Loading,
    )

    init {
        retry()
    }

    fun retry() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            loading.value = true
            try {
                result.value = repository.getLesson(lessonId)
            } finally {
                loading.value = false
            }
        }
    }
}
