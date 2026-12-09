package com.cihatakyol.learning.feature.topics.domain

import kotlinx.coroutines.flow.Flow

interface TopicsRepository {
    fun observeTopics(): Flow<List<Topic>>
    suspend fun refresh(): Result<Unit>
    suspend fun getTopic(id: String): Result<TopicDetail>
    suspend fun getLesson(id: String): Result<LessonDetail>
}
