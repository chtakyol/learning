package com.cihatakyol.learning.feature.topics.domain

import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.AppException
import com.cihatakyol.learning.feature.topics.FakeTopicsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SyncTopicsUseCaseTest {

    @Test
    fun concurrentRefreshCallsRunOnlyOnce() = runTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeTopicsRepository().apply {
            onRefresh = { gate.await() }
        }
        val useCase = SyncTopicsUseCase(repository)

        val first = launch { useCase.refresh() }
        runCurrent()
        assertEquals(1, repository.refreshCalls)

        val second = async { useCase.refresh() }
        runCurrent()

        assertTrue(second.await().isSuccess)
        assertEquals(1, repository.refreshCalls)

        gate.complete(Unit)
        first.join()
        assertEquals(1, repository.refreshCalls)
    }

    @Test
    fun returnsRepositoryFailure() = runTest {
        val repository = FakeTopicsRepository(
            refreshResult = Result.failure(AppException(AppError.Network())),
        )
        val useCase = SyncTopicsUseCase(repository)

        assertTrue(useCase.refresh().isFailure)
    }
}
