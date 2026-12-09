package com.cihatakyol.learning.feature.topics.data

import com.cihatakyol.learning.core.logging.Logger
import com.cihatakyol.learning.core.result.runCatchingAppSuspend
import com.cihatakyol.learning.feature.topics.domain.LessonDetail
import com.cihatakyol.learning.feature.topics.domain.Topic
import com.cihatakyol.learning.feature.topics.domain.TopicDetail
import com.cihatakyol.learning.feature.topics.domain.TopicsRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TopicsApi(private val client: HttpClient) {
    suspend fun getTopics(): List<TopicDto> = client.get("topics").body()
    suspend fun getTopic(id: String): TopicDetailDto = client.get("topics/$id").body()
    suspend fun getLesson(id: String): LessonDetailDto = client.get("lessons/$id").body()
}

class DefaultTopicsRepository(
    private val api: TopicsApi,
    private val dao: TopicDao,
    private val logger: Logger,
) : TopicsRepository {

    override fun observeTopics(): Flow<List<Topic>> =
        dao.observeAll().map { entities -> entities.map(TopicEntity::toDomain) }

    override suspend fun refresh(): Result<Unit> = runCatchingAppSuspend {
        val response = api.getTopics()

        val entities = response.mapIndexed { index, dto ->
            if (dto.lastStudiedAt != null && parseInstantOrNull(dto.lastStudiedAt) == null) {
                logger.debug("Unparseable lastStudiedAt for topic '${dto.id}': ${dto.lastStudiedAt}")
            }
            dto.toEntity(sortIndex = index)
        }

        dao.replaceAll(entities)
    }

    override suspend fun getTopic(id: String): Result<TopicDetail> = runCatchingAppSuspend {
        val response = api.getTopic(id)

        if (response.lastStudiedAt != null && parseInstantOrNull(response.lastStudiedAt) == null) {
            logger.debug("Unparseable lastStudiedAt for topic '${response.id}': ${response.lastStudiedAt}")
        }

        response.modules
            .flatMap { it.lessons }
            .filterNot { isKnownLessonStatus(it.status) }
            .forEach { logger.debug("Unknown lesson status for lesson '${it.id}': ${it.status}") }

        response.toDomain()
    }

    override suspend fun getLesson(id: String): Result<LessonDetail> = runCatchingAppSuspend {
        val response = api.getLesson(id)

        if (!isKnownLessonStatus(response.status)) {
            logger.debug("Unknown lesson status for lesson '${response.id}': ${response.status}")
        }
        if (response.progress?.lastViewedAt != null && parseInstantOrNull(response.progress.lastViewedAt) == null) {
            logger.debug("Unparseable lastViewedAt for lesson '${response.id}': ${response.progress.lastViewedAt}")
        }
        if (response.progress?.completedAt != null && parseInstantOrNull(response.progress.completedAt) == null) {
            logger.debug("Unparseable completedAt for lesson '${response.id}': ${response.progress.completedAt}")
        }

        response.toDomain()
    }
}
