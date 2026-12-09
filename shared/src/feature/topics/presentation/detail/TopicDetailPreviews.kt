package com.cihatakyol.learning.feature.topics.presentation.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.cihatakyol.learning.feature.topics.domain.Lesson
import com.cihatakyol.learning.feature.topics.domain.LessonStatus
import com.cihatakyol.learning.feature.topics.domain.TopicDetail
import com.cihatakyol.learning.feature.topics.domain.TopicModule
import com.cihatakyol.learning.ui.theme.LearningTheme
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

private val previewTopic = TopicDetail(
    id = "a0000000-0000-4000-8000-000000000001",
    title = "Relational Database",
    description = "Tables, keys, SQL, normalization, and transactions.",
    mastery = 0.76,
    completed = 3,
    total = 6,
    ratio = 0.5,
    lastStudiedAt = Clock.System.now() - 2.days,
    modules = listOf(
        TopicModule(
            id = "module-1",
            title = "Foundations",
            lessonCount = 3,
            completedCount = 1,
            mastery = 0.5,
            lessons = listOf(
                Lesson("lesson-1", "What is a Relational Database?", LessonStatus.Studied),
                Lesson("lesson-2", "Tables, Rows, and Keys", LessonStatus.Quizzed),
                Lesson("lesson-3", "SQL Basics", LessonStatus.NeedsReview),
            ),
        ),
        TopicModule(
            id = "module-2",
            title = "Modeling",
            lessonCount = 2,
            completedCount = 0,
            mastery = null,
            lessons = listOf(
                Lesson("lesson-4", "Normalization", LessonStatus.NotStarted),
                Lesson("lesson-5", "Relationships", LessonStatus.NotStarted),
            ),
        ),
    ),
)

@Preview
@Composable
private fun TopicDetailContentPreview() {
    LearningTheme {
        TopicDetailContent(
            state = TopicDetailUiState.Content(previewTopic),
            onBack = {},
            onRetry = {},
            onLessonClick = {},
        )
    }
}

@Preview
@Composable
private fun TopicDetailLoadingPreview() {
    LearningTheme {
        TopicDetailContent(
            state = TopicDetailUiState.Loading,
            onBack = {},
            onRetry = {},
            onLessonClick = {},
        )
    }
}

@Preview
@Composable
private fun TopicDetailErrorPreview() {
    LearningTheme {
        TopicDetailContent(
            state = TopicDetailUiState.Error("Can't reach the server."),
            onBack = {},
            onRetry = {},
            onLessonClick = {},
        )
    }
}

@Preview
@Composable
private fun TopicDetailNotFoundPreview() {
    LearningTheme {
        TopicDetailContent(
            state = TopicDetailUiState.NotFound,
            onBack = {},
            onRetry = {},
            onLessonClick = {},
        )
    }
}
