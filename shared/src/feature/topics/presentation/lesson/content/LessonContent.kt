package com.cihatakyol.learning.feature.topics.presentation.lesson.content

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun LessonContent(
    blocks: List<LessonBlock>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        blocks.forEach { block ->
            LessonBlockView(block = block)
        }
    }
}

@Composable
internal fun LessonBlockView(
    block: LessonBlock,
    modifier: Modifier = Modifier,
) {
    when (block) {
        is LessonBlock.Heading -> {
            val style = when (block.level) {
                1, 2 -> MaterialTheme.typography.headlineSmall
                3 -> MaterialTheme.typography.titleLarge
                4 -> MaterialTheme.typography.titleMedium
                else -> MaterialTheme.typography.titleSmall
            }
            InlineText(
                text = block.text,
                style = style,
                fontWeight = if (block.level <= 2) FontWeight.Bold else FontWeight.SemiBold,
                modifier = modifier.semantics { heading() },
            )
        }

        is LessonBlock.Paragraph -> InlineText(
            text = block.text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = modifier,
        )

        is LessonBlock.BulletList -> ListBlock(
            items = block.items,
            ordered = false,
            modifier = modifier,
        )

        is LessonBlock.OrderedList -> ListBlock(
            items = block.items,
            ordered = true,
            modifier = modifier,
        )

        is LessonBlock.Code -> CodeBlock(block = block, modifier = modifier)
        is LessonBlock.Callout -> CalloutBlock(block = block, modifier = modifier)
        is LessonBlock.Quote -> QuoteBlock(text = block.text, modifier = modifier)
    }
}

@Composable
private fun ListBlock(
    items: List<String>,
    ordered: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items.forEachIndexed { index, item ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (ordered) "${index + 1}." else "•",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(if (ordered) 28.dp else 20.dp),
                )
                InlineText(
                    text = item,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CodeBlock(
    block: LessonBlock.Code,
    modifier: Modifier = Modifier,
) {
    val codeStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        block.language?.let { language ->
            Text(
                text = language,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = FontFamily.Monospace,
            )
        }
        Text(
            text = block.code,
            style = codeStyle,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        )
    }
}

@Composable
private fun CalloutBlock(
    block: LessonBlock.Callout,
    modifier: Modifier = Modifier,
) {
    val accent = when (block.kind) {
        CalloutKind.MentalModel -> MaterialTheme.colorScheme.primary
        CalloutKind.Gotcha -> MaterialTheme.colorScheme.tertiary
    }
    val tint = when (block.kind) {
        CalloutKind.MentalModel -> MaterialTheme.colorScheme.primaryContainer
        CalloutKind.Gotcha -> MaterialTheme.colorScheme.tertiaryContainer
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.45f)),
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(accent),
        )
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = block.kind.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = accent,
            )
            InlineText(
                text = block.text,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun QuoteBlock(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        InlineText(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@Composable
private fun InlineText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle? = null,
) {
    Text(
        text = buildInlineText(
            text = text,
            codeBackground = MaterialTheme.colorScheme.surfaceVariant,
            linkColor = MaterialTheme.colorScheme.primary,
        ),
        style = style,
        color = color,
        fontWeight = fontWeight,
        fontStyle = fontStyle,
        modifier = modifier,
    )
}

internal fun buildInlineText(
    text: String,
    codeBackground: Color,
    linkColor: Color,
): AnnotatedString = buildAnnotatedString {
    parseInlineMarkdown(text).forEach { span ->
        when (span.style) {
            InlineStyle.Normal -> append(span.text)
            InlineStyle.Bold -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append(span.text)
            }

            InlineStyle.Italic -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                append(span.text)
            }

            InlineStyle.Code -> withStyle(
                SpanStyle(
                    fontFamily = FontFamily.Monospace,
                    background = codeBackground,
                ),
            ) {
                append(span.text)
            }

            InlineStyle.Link -> withStyle(SpanStyle(color = linkColor)) {
                append(span.text)
            }
        }
    }
}
