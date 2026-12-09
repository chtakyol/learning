package com.cihatakyol.learning.feature.topics.presentation.catalog.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cihatakyol.learning.feature.topics.domain.Topic
import com.cihatakyol.learning.feature.topics.presentation.common.ProgressBar
import com.cihatakyol.learning.feature.topics.presentation.common.lastStudiedLabel
import com.cihatakyol.learning.feature.topics.presentation.common.masteryLabel
import kotlin.time.Clock

@Composable
fun TopicsHeader(
    topics: List<Topic>,
    modifier: Modifier = Modifier,
) {
    val totalQuestions = topics.sumOf { it.total }
    val topicWord = if (topics.size == 1) "topic" else "topics"
    val questionWord = if (totalQuestions == 1) "question" else "questions"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Topics",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${topics.size} $topicWord · $totalQuestions $questionWord",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun TopicCard(
    topic: Topic,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now = remember { Clock.System.now() }
    val studiedLabel = lastStudiedLabel(topic.lastStudiedAt, now)
    val description = "${topic.title}, ${masteryLabel(topic.mastery)} mastery, " +
        "${topic.completed} of ${topic.total} studied, $studiedLabel"

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = topic.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Metric(
                    label = "mastery",
                    value = masteryLabel(topic.mastery),
                    fraction = topic.mastery?.toFloat(),
                    modifier = Modifier.weight(1f),
                )
                Metric(
                    label = "studied",
                    value = "${topic.completed}/${topic.total}",
                    fraction = topic.ratio.toFloat(),
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = studiedLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Metric(
    label: String,
    value: String,
    fraction: Float?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        ProgressBar(fraction = fraction)
    }
}


