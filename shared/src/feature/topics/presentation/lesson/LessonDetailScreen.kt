package com.cihatakyol.learning.feature.topics.presentation.lesson

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cihatakyol.learning.feature.topics.domain.LessonDetail
import com.cihatakyol.learning.feature.topics.presentation.lesson.content.LessonBlockView
import com.cihatakyol.learning.feature.topics.presentation.lesson.content.parseLessonMarkdown
import com.cihatakyol.learning.ui.components.BackButton
import com.cihatakyol.learning.ui.components.StatusState
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun LessonDetailScreen(
    lessonId: String,
    onBack: () -> Unit,
    onStartQuiz: (topicId: String, lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LessonDetailViewModel = koinViewModel(parameters = { parametersOf(lessonId) }),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LessonDetailContent(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onStartQuiz = onStartQuiz,
        modifier = modifier,
    )
}

@Composable
fun LessonDetailContent(
    state: LessonDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onStartQuiz: (topicId: String, lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        LessonDetailUiState.Loading -> StatusState(onBack = onBack, modifier = modifier) {
            CircularProgressIndicator()
        }

        LessonDetailUiState.NotFound -> StatusState(onBack = onBack, modifier = modifier) {
            Text(
                text = "Lesson not found",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "This lesson may have been removed.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onBack) {
                Text("Back to topic")
            }
        }

        is LessonDetailUiState.Error -> StatusState(onBack = onBack, modifier = modifier) {
            Text(
                text = "Couldn't load this lesson",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = state.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }

        is LessonDetailUiState.Content -> LessonDetailBody(
            lesson = state.lesson,
            onBack = onBack,
            onStartQuiz = onStartQuiz,
            modifier = modifier,
        )
    }
}

@Composable
private fun LessonDetailBody(
    lesson: LessonDetail,
    onBack: () -> Unit,
    onStartQuiz: (topicId: String, lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val blocks = remember(lesson.contentMd) { parseLessonMarkdown(lesson.contentMd) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeContentPadding(),
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                LessonHeader(lesson = lesson, onBack = onBack)
            }

            itemsIndexed(items = blocks, key = { index, _ -> "block-$index" }) { _, block ->
                LessonBlockView(block = block)
            }
        }

        if (lesson.questionCount > 0) {
            QuizCta(
                questionCount = lesson.questionCount,
                onClick = { onStartQuiz(lesson.topicId, lesson.id) },
            )
        }
    }
}

@Composable
private fun QuizCta(
    questionCount: Int,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(text = "Quiz me · ${questionLabel(questionCount)}")
        }
    }
}

@Composable
private fun LessonHeader(
    lesson: LessonDetail,
    onBack: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${lesson.topicTitle} / ${lesson.moduleTitle}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = lesson.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() },
        )

        Text(
            text = questionLabel(lesson.questionCount),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

internal fun questionLabel(count: Int): String = when (count) {
    1 -> "1 question"
    else -> "$count questions"
}
