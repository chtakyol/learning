package com.cihatakyol.learning.feature.topics.presentation.detail

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.AppException
import com.cihatakyol.learning.feature.topics.FakeTopicsRepository
import com.cihatakyol.learning.feature.topics.sampleTopicDetail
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
class TopicDetailViewModelTest {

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
    fun startsInLoadingAndRequestsTheSelectedTopic() = viewModelTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeTopicsRepository().apply {
            onGetTopic = { gate.await() }
        }
        val viewModel = TopicDetailViewModel(topicId = "topic-42", repository = repository)

        try {
            viewModel.uiState.test {
                assertEquals(TopicDetailUiState.Loading, awaitItem())
                runCurrent()
                assertEquals("topic-42", repository.lastRequestedTopicId)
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
        val viewModel = TopicDetailViewModel(topicId = "topic-1", repository = repository)

        try {
            viewModel.uiState.test {
                var content: TopicDetailUiState.Content? = null
                while (content == null) {
                    content = awaitItem() as? TopicDetailUiState.Content
                }

                assertEquals(sampleTopicDetail().title, content.topic.title)
                assertEquals(1, repository.getTopicCalls)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun http404PublishesNotFound() = viewModelTest {
        val repository = FakeTopicsRepository(
            topicDetailResult = Result.failure(AppException(AppError.Http(404))),
        )
        val viewModel = TopicDetailViewModel(topicId = "missing", repository = repository)

        try {
            viewModel.uiState.test {
                var notFound = false
                while (!notFound) {
                    notFound = awaitItem() == TopicDetailUiState.NotFound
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
            topicDetailResult = Result.failure(AppException(AppError.Network())),
        )
        val viewModel = TopicDetailViewModel(topicId = "topic-1", repository = repository)

        try {
            viewModel.uiState.test {
                var error: TopicDetailUiState.Error? = null
                while (error == null) {
                    error = awaitItem() as? TopicDetailUiState.Error
                }

                assertEquals("Can't reach the server.", error.message)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun retryRequestsTheTopicAgain() = viewModelTest {
        val repository = FakeTopicsRepository(
            topicDetailResult = Result.failure(AppException(AppError.Network())),
        )
        val viewModel = TopicDetailViewModel(topicId = "topic-1", repository = repository)

        try {
            viewModel.uiState.test {
                var error: TopicDetailUiState.Error? = null
                while (error == null) {
                    error = awaitItem() as? TopicDetailUiState.Error
                }
                assertEquals(1, repository.getTopicCalls)

                repository.topicDetailResult = Result.success(
                    sampleTopicDetail(title = "After retry"),
                )
                viewModel.retry()

                var content: TopicDetailUiState.Content? = null
                while (content == null) {
                    content = awaitItem() as? TopicDetailUiState.Content
                }

                assertEquals("After retry", content.topic.title)
                assertEquals(2, repository.getTopicCalls)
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
            onGetTopic = { gate.await() }
        }
        val viewModel = TopicDetailViewModel(topicId = "topic-1", repository = repository)

        try {
            runCurrent()
            assertEquals(1, repository.getTopicCalls)

            viewModel.retry()
            viewModel.retry()
            runCurrent()

            assertEquals(1, repository.getTopicCalls)
            gate.complete(Unit)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }
}
