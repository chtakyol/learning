package com.cihatakyol.learning.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Builds the single HTTP client used by shared code. */
class HttpClientFactory(
    private val config: AppConfig,
    private val engine: HttpClientEngine = createHttpClientEngine(),
) {
    fun create(): HttpClient = HttpClient(engine) {
        expectSuccess = true

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    explicitNulls = false
                    isLenient = true
                },
            )
        }

        install(HttpTimeout) {
            requestTimeoutMillis = config.requestTimeoutMillis
            connectTimeoutMillis = config.requestTimeoutMillis
            socketTimeoutMillis = config.requestTimeoutMillis
        }

        install(Logging) {
            level = if (config.debugLogging) LogLevel.INFO else LogLevel.NONE
        }

        defaultRequest {
            url(config.baseUrl)
        }
    }
}
