package com.cihatakyol.learning.feature.topics.presentation.lesson.content

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cihatakyol.learning.ui.theme.LearningTheme

private val previewBlocks = listOf(
    LessonBlock.Heading(level = 2, text = "Why relational?"),
    LessonBlock.Paragraph(
        "A relational database stores data in **tables** made of rows and columns. " +
            "The relational model's superpower is *composition*.",
    ),
    LessonBlock.Callout(
        kind = CalloutKind.MentalModel,
        text = "A table is a set of facts about one kind of thing. A join combines facts.",
    ),
    LessonBlock.Code(
        language = "sql",
        code = "SELECT t.id, t.title\nFROM topics t\nLEFT JOIN lessons l ON l.topic_id = t.id;",
    ),
    LessonBlock.Quote("A generic quotation that is not a labeled callout."),
    LessonBlock.Callout(
        kind = CalloutKind.Gotcha,
        text = "3NF is not the end of redundancy. Denormalization is sometimes deliberate.",
    ),
)

@Preview
@Composable
private fun LessonContentPreview() {
    LearningTheme {
        LessonContent(
            blocks = previewBlocks,
            modifier = Modifier.padding(20.dp),
        )
    }
}
