package com.cihatakyol.learning.core.network

import io.ktor.client.engine.HttpClientEngine

/** Provides the native networking engine of the running platform. */
expect fun createHttpClientEngine(): HttpClientEngine
