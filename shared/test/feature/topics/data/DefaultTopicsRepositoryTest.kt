package com.cihatakyol.learning.feature.topics.data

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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Instant

class DefaultTopicsRepositoryTest {

    private val payload = """
        [
          {
            "id": "a1",
            "title": "Relational Database",
            "description": "Tables and keys.",
            "mastery": null,
            "coverage": {"completed": 0, "total": 6, "ratio": 0},
            "lastStudiedAt": null
          },
          {
            "id": "b1",
            "title": "Jetpack Compose",
            "description": "Composables and state.",
            "mastery": 0.81,
            "coverage": {"completed": 23, "total": 60, "ratio": 0.383},
            "lastStudiedAt": "2026-12-01T10:00:00Z"
          }
        ]
    """.trimIndent()

    private val detailPayload = """
        {
          "id": "a0000000-0000-4000-8000-000000000001",
          "title": "Relational Database",
          "description": "Tables, keys, SQL, normalization, and transactions.",
          "mastery": null,
          "coverage": {"completed": 0, "total": 6, "ratio": 0},
          "lastStudiedAt": null,
          "modules": [
            {
              "id": "a0000000-0000-4000-8000-000000000101",
              "title": "Foundations",
              "lessonCount": 2,
              "completedCount": 1,
              "mastery": 0.5,
              "lessons": [
                {
                  "id": "a0000000-0000-4000-8000-000000000201",
                  "title": "What is a Relational Database?",
                  "status": "studied",
                  "lastViewedAt": "2026-12-01T09:00:00Z",
                  "completedAt": "2026-12-01T10:00:00Z"
                },
                {
                  "id": "a0000000-0000-4000-8000-000000000202",
                  "title": "Tables, Rows, and Keys",
                  "status": "not_started",
                  "lastViewedAt": null,
                  "completedAt": null
                }
              ]
            }
          ]
        }
    """.trimIndent()

    private val lessonPayload = """
        {
          "id": "a0000000-0000-4000-8000-000000000201",
          "title": "What is a Relational Database?",
          "contentMd": "## Why relational?\n\nA relational database stores data in **tables**.",
          "topic": {
            "id": "a0000000-0000-4000-8000-000000000001",
            "title": "Relational Database"
          },
          "module": {
            "id": "a0000000-0000-4000-8000-000000000101",
            "title": "Foundations"
          },
          "questionCount": 3,
          "progress": {
            "lastViewedAt": null,
            "completedAt": null
          },
          "status": "not_started"
        }
    """.trimIndent()

    private fun repository(
        engine: MockEngine,
        dao: FakeTopicDao = FakeTopicDao(),
    ): Pair<DefaultTopicsRepository, FakeTopicDao> {
        val client = HttpClientFactory(
            config = AppConfig(baseUrl = "https://example.test/", debugLogging = false),
            engine = engine,
        ).create()
        val repository = DefaultTopicsRepository(
            api = TopicsApi(client),
            dao = dao,
            logger = Logger("test"),
        )
        return repository to dao
    }

    @Test
    fun storesSnapshotInServerOrder() = runTest {
        val engine = MockEngine {
            respond(
                content = payload,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val (repository, dao) = repository(engine)

        val result = repository.refresh()

        assertTrue(result.isSuccess)
        assertEquals(1, dao.replaceCount)
        assertEquals(listOf("a1", "b1"), dao.stored.value.map { it.id })
        assertEquals(listOf(0, 1), dao.stored.value.map { it.sortIndex })
        assertEquals(Instant.parse("2026-12-01T10:00:00Z").toEpochMilliseconds(), dao.stored.value[1].lastStudiedAtEpochMillis)
    }

    @Test
    fun httpFailureLeavesStoredSnapshotUntouched() = runTest {
        val initial = listOf(sampleEntity())
        val dao = FakeTopicDao(initial.toMutableList())
        val engine = MockEngine { respond("", HttpStatusCode.InternalServerError) }
        val (repository, _) = repository(engine, dao)

        val result = repository.refresh()

        val error = result.appErrorOrNull()
        assertIs<AppError.Http>(error)
        assertEquals(500, error.code)
        assertEquals(initial, dao.stored.value)
        assertEquals(0, dao.replaceCount)
    }

    @Test
    fun emptyResponseReplacesSnapshotWithEmptyList() = runTest {
        val dao = FakeTopicDao(mutableListOf(sampleEntity()))
        val engine = MockEngine {
            respond(
                content = "[]",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val (repository, _) = repository(engine, dao)

        val result = repository.refresh()

        assertTrue(result.isSuccess)
        assertTrue(dao.stored.value.isEmpty())
    }

    @Test
    fun getTopicMapsDetailPayloadAndUsesTopicIdInPath() = runTest {
        var requestedPath = ""
        val engine = MockEngine { request ->
            requestedPath = request.url.encodedPath
            respond(
                content = detailPayload,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val (repository, _) = repository(engine)
        val topicId = "a0000000-0000-4000-8000-000000000001"

        val result = repository.getTopic(topicId)

        assertTrue(result.isSuccess)
        assertEquals("/topics/$topicId", requestedPath)
        val detail = result.getOrThrow()
        assertEquals(topicId, detail.id)
        assertEquals("Relational Database", detail.title)
        assertEquals(0, detail.completed)
        assertEquals(6, detail.total)
        assertEquals(0.0, detail.ratio)
        val module = detail.modules.single()
        assertEquals("Foundations", module.title)
        assertEquals(2, module.lessonCount)
        assertEquals(1, module.completedCount)
        assertEquals(0.5, module.mastery)
        assertEquals(2, module.lessons.size)
    }

    @Test
    fun getTopicHttpNotFoundReturnsHttpError() = runTest {
        val engine = MockEngine { respond("", HttpStatusCode.NotFound) }
        val (repository, _) = repository(engine)

        val result = repository.getTopic("missing")

        val error = result.appErrorOrNull()
        assertIs<AppError.Http>(error)
        assertEquals(404, error.code)
    }

    @Test
    fun getTopicNetworkFailureReturnsNetworkError() = runTest {
        val engine = MockEngine { throw IOException("offline") }
        val (repository, _) = repository(engine)

        val result = repository.getTopic("a0000000-0000-4000-8000-000000000001")

        assertIs<AppError.Network>(result.appErrorOrNull())
    }

    @Test
    fun getLessonMapsPayloadAndUsesLessonIdInPath() = runTest {
        var requestedPath = ""
        val engine = MockEngine { request ->
            requestedPath = request.url.encodedPath
            respond(
                content = lessonPayload,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val (repository, _) = repository(engine)
        val lessonId = "a0000000-0000-4000-8000-000000000201"

        val result = repository.getLesson(lessonId)

        assertTrue(result.isSuccess)
        assertEquals("/lessons/$lessonId", requestedPath)
        val lesson = result.getOrThrow()
        assertEquals(lessonId, lesson.id)
        assertEquals("What is a Relational Database?", lesson.title)
        assertEquals("Relational Database", lesson.topicTitle)
        assertEquals("Foundations", lesson.moduleTitle)
        assertEquals(3, lesson.questionCount)
        assertTrue(lesson.contentMd.startsWith("## Why relational?"))
    }

    @Test
    fun getLessonHttpNotFoundReturnsHttpError() = runTest {
        val engine = MockEngine { respond("", HttpStatusCode.NotFound) }
        val (repository, _) = repository(engine)

        val result = repository.getLesson("missing")

        val error = result.appErrorOrNull()
        assertIs<AppError.Http>(error)
        assertEquals(404, error.code)
    }

    @Test
    fun getLessonNetworkFailureReturnsNetworkError() = runTest {
        val engine = MockEngine { throw IOException("offline") }
        val (repository, _) = repository(engine)

        val result = repository.getLesson("a0000000-0000-4000-8000-000000000201")

        assertIs<AppError.Network>(result.appErrorOrNull())
    }

    private fun sampleEntity() = TopicEntity(
        id = "stale",
        title = "Stale",
        description = "",
        mastery = null,
        coverageCompleted = 0,
        coverageTotal = 0,
        coverageRatio = 0.0,
        lastStudiedAtEpochMillis = null,
        sortIndex = 0,
    )
}

internal class FakeTopicDao(
    initial: MutableList<TopicEntity> = mutableListOf(),
) : TopicDao {
    val stored = MutableStateFlow<List<TopicEntity>>(initial)
    var replaceCount = 0

    override fun observeAll(): Flow<List<TopicEntity>> = stored

    override suspend fun upsertAll(topics: List<TopicEntity>) {
        stored.value = topics
    }

    override suspend fun clear() {
        stored.value = emptyList()
    }

    override suspend fun replaceAll(topics: List<TopicEntity>) {
        replaceCount++
        stored.value = topics
    }
}
