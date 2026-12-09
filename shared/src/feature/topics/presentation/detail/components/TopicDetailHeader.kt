package com.cihatakyol.learning.feature.topics.presentation.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cihatakyol.learning.feature.topics.domain.TopicDetail
import com.cihatakyol.learning.ui.components.BackButton
import com.cihatakyol.learning.feature.topics.presentation.common.ProgressBar
import com.cihatakyol.learning.feature.topics.presentation.common.lastStudiedLabel
import com.cihatakyol.learning.feature.topics.presentation.common.masteryLabel
import kotlin.math.roundToInt
import kotlin.time.Clock

@Composable
internal fun TopicDetailHeader(
    topic: TopicDetail,
    onBack: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = topic.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = topic.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        TopicSummary(topic = topic)
    }
}

@Composable
private fun TopicSummary(topic: TopicDetail) {
    val now = remember { Clock.System.now() }
    val studied = lastStudiedLabel(topic.lastStudiedAt, now)
    val masteryDescription = topic.mastery
        ?.let { "${(it * 100).roundToInt()} percent mastery" }
        ?: "mastery not available"
    val summaryDescription = "$masteryDescription, ${topic.completed} of ${topic.total} studied, $studied"

    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = summaryDescription
        },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            DetailMetric(
                label = "mastery",
                value = masteryLabel(topic.mastery),
                fraction = topic.mastery?.toFloat(),
                modifier = Modifier.weight(1f),
            )
            DetailMetric(
                label = "studied",
                value = "${topic.completed}/${topic.total}",
                fraction = topic.ratio.toFloat(),
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = studied,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DetailMetric(
    label: String,
    value: String,
    fraction: Float?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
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
