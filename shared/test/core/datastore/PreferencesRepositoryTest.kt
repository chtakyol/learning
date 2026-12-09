package com.cihatakyol.learning.core.datastore

import app.cash.turbine.test
import com.cihatakyol.learning.core.TestDispatcherProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PreferencesRepositoryTest {

    @Test
    fun emitsDocumentedDefaultBeforeFirstWrite() = runTest {
        val repository = PreferencesRepository(
            dataStore = FakeDataStore(),
            dispatchers = TestDispatcherProvider(UnconfinedTestDispatcher(testScheduler)),
        )

        assertFalse(repository.firstLaunchCompleted.first())
    }

    @Test
    fun emitsUpdatesToActiveObserver() = runTest {
        val repository = PreferencesRepository(
            dataStore = FakeDataStore(),
            dispatchers = TestDispatcherProvider(UnconfinedTestDispatcher(testScheduler)),
        )

        repository.firstLaunchCompleted.test {
            assertFalse(awaitItem())

            repository.setFirstLaunchCompleted(true)

            assertTrue(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
