package com.cihatakyol.learning.feature.topics

import com.cihatakyol.learning.feature.topics.domain.Lesson
import com.cihatakyol.learning.feature.topics.domain.LessonDetail
import com.cihatakyol.learning.feature.topics.domain.LessonStatus
import com.cihatakyol.learning.feature.topics.domain.Topic
import com.cihatakyol.learning.feature.topics.domain.TopicDetail
import com.cihatakyol.learning.feature.topics.domain.TopicModule
import com.cihatakyol.learning.feature.topics.domain.TopicsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeTopicsRepository(
    initialTopics: List<Topic> = emptyList(),
    var refreshResult: Result<Unit> = Result.success(Unit),
    var topicDetailResult: Result<TopicDetail> = Result.success(sampleTopicDetail()),
    var lessonDetailResult: Result<LessonDetail> = Result.success(sampleLessonDetail()),
) : TopicsRepository {
    private val topicsState = MutableStateFlow(initialTopics)

    var refreshCalls = 0
        private set

    var getTopicCalls = 0
        private set

    var lastRequestedTopicId: String? = null
        private set

    var getLessonCalls = 0
        private set

    var lastRequestedLessonId: String? = null
        private set

    var onRefresh: suspend () -> Unit = {}
    var onGetTopic: suspend () -> Unit = {}
    var onGetLesson: suspend () -> Unit = {}

    override fun observeTopics(): Flow<List<Topic>> = topicsState

    override suspend fun refresh(): Result<Unit> {
        refreshCalls++
        onRefresh()
        return refreshResult
    }

    override suspend fun getTopic(id: String): Result<TopicDetail> {
        getTopicCalls++
        lastRequestedTopicId = id
        onGetTopic()
        return topicDetailResult
    }

    override suspend fun getLesson(id: String): Result<LessonDetail> {
        getLessonCalls++
        lastRequestedLessonId = id
        onGetLesson()
        return lessonDetailResult
    }

    fun emit(topics: List<Topic>) {
        topicsState.value = topics
    }
}

internal fun sampleTopic(
    id: String = "topic-1",
    title: String = "Relational Database",
    mastery: Double? = 0.76,
    completed: Int = 3,
    total: Int = 6,
    ratio: Double = 0.5,
    lastStudiedAt: kotlin.time.Instant? = null,
): Topic = Topic(
    id = id,
    title = title,
    description = "description",
    mastery = mastery,
    completed = completed,
    total = total,
    ratio = ratio,
    lastStudiedAt = lastStudiedAt,
)

internal fun sampleTopicDetail(
    id: String = "topic-1",
    title: String = "Relational Database",
    mastery: Double? = 0.76,
    completed: Int = 3,
    total: Int = 6,
    ratio: Double = 0.5,
    lastStudiedAt: kotlin.time.Instant? = null,
    modules: List<TopicModule> = listOf(sampleModule()),
): TopicDetail = TopicDetail(
    id = id,
    title = title,
    description = "Tables, keys, SQL, normalization, and transactions.",
    mastery = mastery,
    completed = completed,
    total = total,
    ratio = ratio,
    lastStudiedAt = lastStudiedAt,
    modules = modules,
)

internal fun sampleModule(
    id: String = "module-1",
    title: String = "Foundations",
    lessonCount: Int = 2,
    completedCount: Int = 1,
    mastery: Double? = 0.5,
    lessons: List<Lesson> = listOf(
        sampleLesson(id = "lesson-1", title = "What is a Relational Database?", status = LessonStatus.Studied),
        sampleLesson(id = "lesson-2", title = "Tables, Rows, and Keys", status = LessonStatus.NotStarted),
    ),
): TopicModule = TopicModule(
    id = id,
    title = title,
    lessonCount = lessonCount,
    completedCount = completedCount,
    mastery = mastery,
    lessons = lessons,
)

internal fun sampleLesson(
    id: String = "lesson-1",
    title: String = "What is a Relational Database?",
    status: LessonStatus = LessonStatus.NotStarted,
): Lesson = Lesson(
    id = id,
    title = title,
    status = status,
)

internal val sampleLessonContent = """
    ## Why relational?

    A relational database stores data in **tables** made of rows and columns. Each row is one record.

    > Mental model: A table is a set of facts; a join combines facts.

    ```sql
    SELECT t.id, t.title
    FROM topics t;
    ```

    > Gotcha: Denormalization is sometimes deliberate.
""".trimIndent()

internal fun sampleLessonDetail(
    id: String = "a0000000-0000-4000-8000-000000000201",
    title: String = "What is a Relational Database?",
    contentMd: String = sampleLessonContent,
    questionCount: Int = 3,
    status: LessonStatus = LessonStatus.NotStarted,
): LessonDetail = LessonDetail(
    id = id,
    title = title,
    contentMd = contentMd,
    topicId = "a0000000-0000-4000-8000-000000000001",
    topicTitle = "Relational Database",
    moduleId = "a0000000-0000-4000-8000-000000000101",
    moduleTitle = "Foundations",
    questionCount = questionCount,
    status = status,
    lastViewedAt = null,
    completedAt = null,
)
