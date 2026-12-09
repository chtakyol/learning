package com.cihatakyol.learning.feature.quiz.presentation.quiz.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cihatakyol.learning.feature.quiz.domain.QuestionOption
import com.cihatakyol.learning.feature.quiz.domain.QuestionType

@Composable
internal fun QuizOptionRow(
    option: QuestionOption,
    type: QuestionType,
    selected: Boolean,
    checked: Boolean,
    onClick: () -> Unit,
) {
    val multi = type == QuestionType.MultiSelect
    val shape = RoundedCornerShape(12.dp)
    val correct = checked && option.isCorrect
    val wrong = checked && selected && !option.isCorrect

    val background = when {
        correct -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        wrong -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
        selected -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val borderColor = when {
        correct -> MaterialTheme.colorScheme.primary
        wrong -> MaterialTheme.colorScheme.error
        selected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val semanticsLabel = buildString {
        append(option.label)
        when {
            correct -> append(", correct answer")
            wrong -> append(", your answer, incorrect")
        }
        append(if (selected) ", selected" else ", not selected")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .selectable(
                selected = selected,
                enabled = !checked,
                role = if (multi) Role.Checkbox else Role.RadioButton,
                onClick = onClick,
            )
            .clearAndSetSemantics {
                role = if (multi) Role.Checkbox else Role.RadioButton
                this.selected = selected
                contentDescription = semanticsLabel
                if (checked) {
                    disabled()
                } else {
                    onClick(label = "Select") {
                        onClick()
                        true
                    }
                }
            }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SelectionIndicator(
            selected = selected,
            multi = multi,
            enabled = !checked,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = option.label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        when {
            correct -> FeedbackTag(text = "Correct", color = MaterialTheme.colorScheme.primary)
            wrong -> FeedbackTag(text = "Your answer", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun SelectionIndicator(
    selected: Boolean,
    multi: Boolean,
    enabled: Boolean,
) {
    val shape = if (multi) RoundedCornerShape(6.dp) else CircleShape
    val activeColor = if (enabled) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(shape)
            .background(if (selected) activeColor else Color.Transparent)
            .border(1.dp, if (selected) activeColor else MaterialTheme.colorScheme.outline, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected && multi) {
            Text(
                text = "✓",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 12.sp,
            )
        } else if (selected) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimary),
            )
        }
    }
}

@Composable
private fun FeedbackTag(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = color,
    )
}
