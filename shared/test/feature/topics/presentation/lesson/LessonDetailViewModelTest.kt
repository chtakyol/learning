package com.cihatakyol.learning.feature.topics.presentation.lesson

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.AppException
import com.cihatakyol.learning.feature.topics.FakeTopicsRepository
import com.cihatakyol.learning.feature.topics.sampleLessonDetail
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class LessonDetailViewModelTest {

    private fun viewModelTest(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            block()
        } finally {
            advanceUntilIdle()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun startsInLoadingAndRequestsTheSelectedLesson() = viewModelTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeTopicsRepository().apply {
            onGetLesson = { gate.await() }
        }
        val viewModel = LessonDetailViewModel(lessonId = "lesson-42", repository = repository)

        try {
            viewModel.uiState.test {
                assertEquals(LessonDetailUiState.Loading, awaitItem())
                runCurrent()
                assertEquals("lesson-42", repository.lastRequestedLessonId)
                gate.complete(Unit)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun successfulLoadPublishesContent() = viewModelTest {
        val repository = FakeTopicsRepository()
        val viewModel = LessonDetailViewModel(lessonId = "lesson-1", repository = repository)

        try {
            viewModel.uiState.test {
                var content: LessonDetailUiState.Content? = null
                while (content == null) {
                    content = awaitItem() as? LessonDetailUiState.Content
                }

                assertEquals(sampleLessonDetail().title, content.lesson.title)
                assertEquals(1, repository.getLessonCalls)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun http404PublishesNotFound() = viewModelTest {
        val repository = FakeTopicsRepository(
            lessonDetailResult = Result.failure(AppException(AppError.Http(404))),
        )
        val viewModel = LessonDetailViewModel(lessonId = "missing", repository = repository)

        try {
            viewModel.uiState.test {
                var notFound = false
                while (!notFound) {
                    notFound = awaitItem() == LessonDetailUiState.NotFound
                }
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun networkFailurePublishesError() = viewModelTest {
        val repository = FakeTopicsRepository(
            lessonDetailResult = Result.failure(AppException(AppError.Network())),
        )
        val viewModel = LessonDetailViewModel(lessonId = "lesson-1", repository = repository)

        try {
            viewModel.uiState.test {
                var error: LessonDetailUiState.Error? = null
                while (error == null) {
                    error = awaitItem() as? LessonDetailUiState.Error
                }

                assertEquals("Can't reach the server.", error.message)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun retryRequestsTheLessonAgain() = viewModelTest {
        val repository = FakeTopicsRepository(
            lessonDetailResult = Result.failure(AppException(AppError.Network())),
        )
        val viewModel = LessonDetailViewModel(lessonId = "lesson-1", repository = repository)

        try {
            viewModel.uiState.test {
                var error: LessonDetailUiState.Error? = null
                while (error == null) {
                    error = awaitItem() as? LessonDetailUiState.Error
                }
                assertEquals(1, repository.getLessonCalls)

                repository.lessonDetailResult = Result.success(
                    sampleLessonDetail(title = "After retry"),
                )
                viewModel.retry()

                var content: LessonDetailUiState.Content? = null
                while (content == null) {
                    content = awaitItem() as? LessonDetailUiState.Content
                }

                assertEquals("After retry", content.lesson.title)
                assertEquals(2, repository.getLessonCalls)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun retryWhileLoadingDoesNotStartAnotherRequest() = viewModelTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeTopicsRepository().apply {
            onGetLesson = { gate.await() }
        }
        val viewModel = LessonDetailViewModel(lessonId = "lesson-1", repository = repository)

        try {
            runCurrent()
            assertEquals(1, repository.getLessonCalls)

            viewModel.retry()
            viewModel.retry()
            runCurrent()

            assertEquals(1, repository.getLessonCalls)
            gate.complete(Unit)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }
}
