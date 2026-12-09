package com.cihatakyol.learning.core

import com.cihatakyol.learning.core.dispatchers.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher

internal class TestDispatcherProvider(
    private val dispatcher: CoroutineDispatcher,
) : DispatcherProvider {
    override val default: CoroutineDispatcher = dispatcher
    override val io: CoroutineDispatcher = dispatcher
    override val main: CoroutineDispatcher = dispatcher
}
