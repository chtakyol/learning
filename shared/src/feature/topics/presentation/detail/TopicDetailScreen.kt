package com.cihatakyol.learning.feature.topics.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cihatakyol.learning.feature.topics.domain.TopicDetail
import com.cihatakyol.learning.ui.components.StatusState
import com.cihatakyol.learning.feature.topics.presentation.detail.components.ModuleSection
import com.cihatakyol.learning.feature.topics.presentation.detail.components.TopicDetailHeader
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TopicDetailScreen(
    topicId: String,
    onBack: () -> Unit,
    onLessonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TopicDetailViewModel = koinViewModel(parameters = { parametersOf(topicId) }),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    TopicDetailContent(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onLessonClick = onLessonClick,
        modifier = modifier,
    )
}

@Composable
fun TopicDetailContent(
    state: TopicDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onLessonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        TopicDetailUiState.Loading -> StatusState(onBack = onBack, modifier = modifier) {
            CircularProgressIndicator()
        }

        TopicDetailUiState.NotFound -> StatusState(onBack = onBack, modifier = modifier) {
            Text(
                text = "Topic not found",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "This topic may have been removed.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onBack) {
                Text("Back to topics")
            }
        }

        is TopicDetailUiState.Error -> StatusState(onBack = onBack, modifier = modifier) {
            Text(
                text = "Couldn't load this topic",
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

        is TopicDetailUiState.Content -> TopicDetailList(
            topic = state.topic,
            onBack = onBack,
            onLessonClick = onLessonClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun TopicDetailList(
    topic: TopicDetail,
    onBack: () -> Unit,
    onLessonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .safeContentPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            TopicDetailHeader(topic = topic, onBack = onBack)
        }

        items(items = topic.modules, key = { it.id }) { module ->
            ModuleSection(module = module, onLessonClick = onLessonClick)
        }
    }
}
