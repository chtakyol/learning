package com.cihatakyol.learning.feature.quiz.data

import com.cihatakyol.learning.core.logging.Logger
import com.cihatakyol.learning.core.result.runCatchingAppSuspend
import com.cihatakyol.learning.feature.quiz.domain.QuestionSet
import com.cihatakyol.learning.feature.quiz.domain.QuizRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class QuizApi(private val client: HttpClient) {
    suspend fun getQuestions(topicId: String, lessonId: String): QuestionSetDto =
        client.get("questions/$topicId/$lessonId").body()
}

class DefaultQuizRepository(
    private val api: QuizApi,
    private val logger: Logger,
) : QuizRepository {

    override suspend fun getQuestions(topicId: String, lessonId: String): Result<QuestionSet> =
        runCatchingAppSuspend {
            val response = api.getQuestions(topicId = topicId, lessonId = lessonId)

            response.questions
                .filterNot { isKnownQuestionType(it.type) }
                .forEach { logger.debug("Unknown question type for question '${it.id}': ${it.type}") }

            response.toDomain()
        }
}
