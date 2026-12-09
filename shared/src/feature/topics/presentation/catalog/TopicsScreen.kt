package com.cihatakyol.learning.feature.topics.presentation.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cihatakyol.learning.feature.topics.domain.Topic
import com.cihatakyol.learning.feature.topics.presentation.catalog.components.TopicCard
import com.cihatakyol.learning.feature.topics.presentation.catalog.components.TopicsHeader
import com.cihatakyol.learning.ui.theme.LearningTheme
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TopicsScreen(
    onTopicClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TopicsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    TopicsContent(
        state = state,
        onRetry = viewModel::retry,
        onTopicClick = onTopicClick,
        modifier = modifier,
    )
}

@Composable
fun TopicsContent(
    state: TopicsUiState,
    onRetry: () -> Unit,
    onTopicClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        TopicsUiState.Loading -> LoadingState(modifier)
        TopicsUiState.Empty -> EmptyState(modifier)
        is TopicsUiState.Error -> ErrorState(state.message, onRetry, modifier)
        is TopicsUiState.Content -> TopicList(state, onTopicClick, modifier)
    }
}

@Composable
private fun TopicList(
    state: TopicsUiState.Content,
    onTopicClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .safeContentPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            TopicsHeader(topics = state.topics)
        }

        if (state.refreshErrorMessage != null) {
            item(key = "refresh-error") {
                RefreshErrorBanner(message = state.refreshErrorMessage)
            }
        }

        items(items = state.topics, key = { it.id }) { topic ->
            TopicCard(
                topic = topic,
                onClick = { onTopicClick(topic.id) },
            )
        }
    }
}

@Composable
private fun RefreshErrorBanner(message: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Text(
            text = "Couldn't refresh. $message",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp),
        )
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .safeContentPadding(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    CenteredMessage(
        title = "No topics yet",
        body = "The catalogue will appear after the first successful sync.",
        modifier = modifier,
    )
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .safeContentPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Couldn't load topics",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
private fun CenteredMessage(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .safeContentPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview
@Composable
private fun TopicsContentPreview() {
    LearningTheme {
        TopicsContent(
            state = TopicsUiState.Content(
                topics = listOf(
                    ReviewTopic(
                        id = "1",
                        title = "Relational Database",
                        mastery = 0.76,
                        completed = 3,
                        total = 6,
                        ratio = 0.5,
                        daysAgo = 2,
                    ),
                    ReviewTopic(
                        id = "2",
                        title = "Security Basics",
                        mastery = null,
                        completed = 12,
                        total = 20,
                        ratio = 0.6,
                        daysAgo = null,
                    ),
                ),
                isRefreshing = false,
                refreshErrorMessage = null,
            ),
            onRetry = {},
            onTopicClick = {},
        )
    }
}

private fun ReviewTopic(
    id: String,
    title: String,
    mastery: Double?,
    completed: Int,
    total: Int,
    ratio: Double,
    daysAgo: Int?,
): Topic = Topic(
    id = id,
    title = title,
    description = "",
    mastery = mastery,
    completed = completed,
    total = total,
    ratio = ratio,
    lastStudiedAt = daysAgo?.let { Clock.System.now() - it.days },
)
