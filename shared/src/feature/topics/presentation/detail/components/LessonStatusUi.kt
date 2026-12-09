package com.cihatakyol.learning.feature.topics.presentation.detail.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cihatakyol.learning.feature.topics.domain.LessonStatus

internal fun LessonStatus.label(): String = when (this) {
    LessonStatus.NotStarted -> "Not started"
    LessonStatus.Studied -> "Studied"
    LessonStatus.Quizzed -> "Quizzed"
    LessonStatus.NeedsReview -> "Review"
}

internal fun LessonStatus.glyph(): String = when (this) {
    LessonStatus.NotStarted -> "○"
    LessonStatus.Studied -> "✓"
    LessonStatus.Quizzed -> "◉"
    LessonStatus.NeedsReview -> "!"
}

@Composable
internal fun LessonStatus.color(): Color = when (this) {
    LessonStatus.NotStarted -> MaterialTheme.colorScheme.onSurfaceVariant
    LessonStatus.Studied -> MaterialTheme.colorScheme.onSurface
    LessonStatus.Quizzed -> MaterialTheme.colorScheme.primary
    LessonStatus.NeedsReview -> MaterialTheme.colorScheme.error
}
