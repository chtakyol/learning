package com.cihatakyol.learning.core.dispatchers

import com.cihatakyol.learning.core.TestDispatcherProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame

class DispatcherProviderTest {

    @Test
    fun defaultProviderExposesThreeDistinctDispatchers() {
        val provider = DefaultDispatcherProvider()

        assertEquals(Dispatchers.Default, provider.default)
        assertNotEquals(provider.default, provider.io)
        assertNotEquals(provider.io, provider.main)
    }

    @Test
    fun dispatchersCanBeReplaced() {
        val replacement = StandardTestDispatcher()

        val provider = TestDispatcherProvider(replacement)

        assertSame(replacement, provider.default)
        assertSame(replacement, provider.io)
        assertSame(replacement, provider.main)
    }
}
