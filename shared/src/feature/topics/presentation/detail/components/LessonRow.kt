package com.cihatakyol.learning.feature.topics.presentation.detail.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import com.cihatakyol.learning.feature.topics.domain.Lesson

@Composable
internal fun LessonRow(
    lesson: Lesson,
    onClick: () -> Unit,
) {
    val label = lesson.status.label()
    val color = lesson.status.color()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = "${lesson.title}, $label"
                role = Role.Button
                onClick(label = "Open lesson") {
                    onClick()
                    true
                }
            }
            .padding(start = 26.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = lesson.status.glyph(),
            style = MaterialTheme.typography.bodyMedium,
            color = color,
            modifier = Modifier.width(24.dp),
        )
        Text(
            text = lesson.title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}
