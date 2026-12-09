package com.cihatakyol.learning.feature.topics.presentation.lesson

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.cihatakyol.learning.feature.topics.domain.LessonDetail
import com.cihatakyol.learning.feature.topics.domain.LessonStatus
import com.cihatakyol.learning.ui.theme.LearningTheme

private val previewContent = """
    ## Why relational?

    A relational database stores data in **tables** made of rows and columns. Each row is one record; each column has a type and meaning.

    The relational model's superpower is *composition*: because every table has a stable identity, tables can be joined to answer questions no single table answers.

    > Mental model: A table is a set of facts about one kind of thing. A join is a question that combines facts about several kinds of thing.

    ```sql
    SELECT t.id, t.title
    FROM topics t
    LEFT JOIN lessons l ON l.topic_id = t.id
    GROUP BY t.id, t.title;
    ```

    > Gotcha: 3NF is not the end of redundancy. Denormalization is sometimes deliberate.
""".trimIndent()

private val previewLesson = LessonDetail(
    id = "a0000000-0000-4000-8000-000000000201",
    title = "What is a Relational Database?",
    contentMd = previewContent,
    topicId = "a0000000-0000-4000-8000-000000000001",
    topicTitle = "Relational Database",
    moduleId = "a0000000-0000-4000-8000-000000000101",
    moduleTitle = "Foundations",
    questionCount = 3,
    status = LessonStatus.NotStarted,
    lastViewedAt = null,
    completedAt = null,
)

@Preview
@Composable
private fun LessonDetailContentPreview() {
    LearningTheme {
        LessonDetailContent(
            state = LessonDetailUiState.Content(previewLesson),
            onBack = {},
            onRetry = {},
            onStartQuiz = { _, _ -> },
        )
    }
}

@Preview
@Composable
private fun LessonDetailLoadingPreview() {
    LearningTheme {
        LessonDetailContent(
            state = LessonDetailUiState.Loading,
            onBack = {},
            onRetry = {},
            onStartQuiz = { _, _ -> },
        )
    }
}

@Preview
@Composable
private fun LessonDetailErrorPreview() {
    LearningTheme {
        LessonDetailContent(
            state = LessonDetailUiState.Error("Can't reach the server."),
            onBack = {},
            onRetry = {},
            onStartQuiz = { _, _ -> },
        )
    }
}

@Preview
@Composable
private fun LessonDetailNotFoundPreview() {
    LearningTheme {
        LessonDetailContent(
            state = LessonDetailUiState.NotFound,
            onBack = {},
            onRetry = {},
            onStartQuiz = { _, _ -> },
        )
    }
}
