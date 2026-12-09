package com.cihatakyol.learning.feature.topics.presentation.catalog

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.AppException
import com.cihatakyol.learning.feature.topics.FakeTopicsRepository
import com.cihatakyol.learning.feature.topics.domain.SyncTopicsUseCase
import com.cihatakyol.learning.feature.topics.sampleTopic
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TopicsViewModelTest {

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
    fun initialLoadingState() = viewModelTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeTopicsRepository().apply {
            onRefresh = { gate.await() }
        }
        val viewModel = TopicsViewModel(SyncTopicsUseCase(repository))

        try {
            viewModel.uiState.test {
                assertEquals(TopicsUiState.Loading, awaitItem())
                gate.complete(Unit)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun cachedContentVisibleWhileRefreshRuns() = viewModelTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeTopicsRepository(listOf(sampleTopic())).apply {
            onRefresh = { gate.await() }
        }
        val viewModel = TopicsViewModel(SyncTopicsUseCase(repository))

        try {
            viewModel.uiState.test {
                var content: TopicsUiState.Content? = null
                while (content == null) {
                    content = awaitItem() as? TopicsUiState.Content
                }

                assertEquals(1, content.topics.size)
                assertTrue(content.isRefreshing)

                gate.complete(Unit)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun refreshFailureWithCacheKeepsContentAndSurfacesMessage() = viewModelTest {
        val repository = FakeTopicsRepository(
            initialTopics = listOf(sampleTopic()),
            refreshResult = Result.failure(AppException(AppError.Network())),
        )
        val viewModel = TopicsViewModel(SyncTopicsUseCase(repository))

        try {
            viewModel.uiState.test {
                var content: TopicsUiState.Content? = null
                while (content?.refreshErrorMessage == null) {
                    content = awaitItem() as? TopicsUiState.Content
                }

                assertEquals(1, content.topics.size)
                assertEquals("Can't reach the server.", content.refreshErrorMessage)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun refreshFailureWithoutCacheShowsError() = viewModelTest {
        val repository = FakeTopicsRepository(
            refreshResult = Result.failure(AppException(AppError.Network())),
        )
        val viewModel = TopicsViewModel(SyncTopicsUseCase(repository))

        try {
            viewModel.uiState.test {
                var error: TopicsUiState.Error? = null
                while (error == null) {
                    error = awaitItem() as? TopicsUiState.Error
                }

                assertEquals("Can't reach the server.", error.message)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun retryRequestsCatalogueAgain() = viewModelTest {
        val repository = FakeTopicsRepository(
            refreshResult = Result.failure(AppException(AppError.Network())),
        )
        val viewModel = TopicsViewModel(SyncTopicsUseCase(repository))

        try {
            viewModel.uiState.test {
                var error: TopicsUiState.Error? = null
                while (error == null) {
                    error = awaitItem() as? TopicsUiState.Error
                }
                assertEquals(1, repository.refreshCalls)

                repository.refreshResult = Result.success(Unit)
                viewModel.retry()

                var becameEmpty = false
                while (!becameEmpty) {
                    becameEmpty = awaitItem() == TopicsUiState.Empty
                }

                assertEquals(2, repository.refreshCalls)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }
}
