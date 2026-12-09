package com.cihatakyol.learning.core.network

import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.appErrorOrNull
import com.cihatakyol.learning.core.result.runCatchingAppSuspend
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class HttpClientFactoryTest {

    @Serializable
    private data class Item(val id: Int, val title: String)

    private fun factory(
        engine: MockEngine,
        timeoutMillis: Long = 5_000,
    ) = HttpClientFactory(
        config = AppConfig(
            baseUrl = "https://example.test/",
            requestTimeoutMillis = timeoutMillis,
            debugLogging = false,
        ),
        engine = engine,
    )

    private fun jsonEngine(body: String, status: HttpStatusCode = HttpStatusCode.OK) = MockEngine {
        respond(
            content = body,
            status = status,
            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
        )
    }

    @Test
    fun decodesJsonResponse() = runTest {
        val client = factory(jsonEngine("""{"id":1,"title":"hello"}""")).create()

        val item = client.get("items/1").body<Item>()

        assertEquals(Item(1, "hello"), item)
    }

    @Test
    fun nonSuccessStatusMapsToHttpCategory() = runTest {
        val client = factory(jsonEngine("", HttpStatusCode.NotFound)).create()

        val result = runCatchingAppSuspend { client.get("missing") }
        val error = result.appErrorOrNull()

        assertIs<AppError.Http>(error)
        assertEquals(404, error.code)
    }

    @Test
    fun malformedPayloadMapsToSerializationCategory() = runTest {
        val client = factory(jsonEngine("not-json")).create()

        val result = runCatchingAppSuspend { client.get("items/1").body<Item>() }
        val error = result.appErrorOrNull()

        assertIs<AppError.Serialization>(error)
    }

    @Test
    fun exceededTimeoutMapsToTimeoutCategory() = runTest {
        val client = factory(
            engine = MockEngine {
                delay(500)
                respond("", HttpStatusCode.OK)
            },
            timeoutMillis = 50,
        ).create()

        val result = runCatchingAppSuspend { client.get("slow").bodyAsText() }
        val error = result.appErrorOrNull()

        assertIs<AppError.Timeout>(error)
        assertTrue(result.isFailure)
    }
}
