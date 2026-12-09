package com.cihatakyol.learning.feature.quiz.data

import com.cihatakyol.learning.core.logging.Logger
import com.cihatakyol.learning.core.network.AppConfig
import com.cihatakyol.learning.core.network.HttpClientFactory
import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.appErrorOrNull
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DefaultQuizRepositoryTest {

    private val payload = """
        {
          "version": "f6edee49",
          "questions": [
            {
              "id": "q1",
              "topicId": "topic-1",
              "moduleId": "module-1",
              "lessonId": "lesson-1",
              "type": "single_choice",
              "prompt": "What is a relation?",
              "codeText": null,
              "codeLanguage": null,
              "explanation": "A table.",
              "sortOrder": 0,
              "options": [
                {"id": "o1", "label": "A table", "isCorrect": true, "sortOrder": 0},
                {"id": "o2", "label": "An index", "isCorrect": false, "sortOrder": 1}
              ]
            }
          ]
        }
    """.trimIndent()

    private fun repository(engine: MockEngine): DefaultQuizRepository {
        val client = HttpClientFactory(
            config = AppConfig(baseUrl = "https://example.test/", debugLogging = false),
            engine = engine,
        ).create()
        return DefaultQuizRepository(api = QuizApi(client), logger = Logger("test"))
    }

    @Test
    fun getQuestionsMapsPayloadAndUsesBothIdsInPath() = runTest {
        var requestedPath = ""
        val engine = MockEngine { request ->
            requestedPath = request.url.encodedPath
            respond(
                content = payload,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val repository = repository(engine)

        val result = repository.getQuestions("topic-1", "lesson-1")

        assertTrue(result.isSuccess)
        assertEquals("/questions/topic-1/lesson-1", requestedPath)
        val set = result.getOrThrow()
        assertEquals("f6edee49", set.version)
        assertEquals("q1", set.questions.single().id)
        assertEquals("What is a relation?", set.questions.single().prompt)
        assertEquals(2, set.questions.single().options.size)
    }

    @Test
    fun http404ReturnsHttpError() = runTest {
        val engine = MockEngine { respond("", HttpStatusCode.NotFound) }

        val result = repository(engine).getQuestions("topic-1", "lesson-1")

        val error = result.appErrorOrNull()
        assertIs<AppError.Http>(error)
        assertEquals(404, error.code)
    }

    @Test
    fun networkFailureReturnsNetworkError() = runTest {
        val engine = MockEngine { throw IOException("offline") }

        val result = repository(engine).getQuestions("topic-1", "lesson-1")

        assertIs<AppError.Network>(result.appErrorOrNull())
    }
}
