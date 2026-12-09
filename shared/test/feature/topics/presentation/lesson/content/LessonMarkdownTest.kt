package com.cihatakyol.learning.feature.topics.presentation.lesson.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LessonMarkdownTest {

    @Test
    fun blankContentProducesNoBlocks() {
        assertEquals(emptyList(), parseLessonMarkdown(""))
        assertEquals(emptyList(), parseLessonMarkdown("   \n\n"))
    }

    @Test
    fun parsesHeadingsAndParagraphs() {
        val blocks = parseLessonMarkdown(
            """
            ## Why relational?

            A relational database stores data.
            It uses tables.
            """.trimIndent(),
        )

        assertEquals(
            listOf(
                LessonBlock.Heading(2, "Why relational?"),
                LessonBlock.Paragraph("A relational database stores data. It uses tables."),
            ),
            blocks,
        )
    }

    @Test
    fun parsesBulletAndOrderedLists() {
        val blocks = parseLessonMarkdown(
            """
            - Tables
            * Keys
            + Rows

            1. First
            2. Second
            """.trimIndent(),
        )

        assertEquals(
            listOf(
                LessonBlock.BulletList(listOf("Tables", "Keys", "Rows")),
                LessonBlock.OrderedList(listOf("First", "Second")),
            ),
            blocks,
        )
    }

    @Test
    fun parsesFencedCodeWithLanguage() {
        val blocks = parseLessonMarkdown(
            """
            ```sql
            SELECT t.id, t.title
            FROM topics t;
            ```
            """.trimIndent(),
        )

        assertEquals(
            listOf(
                LessonBlock.Code(
                    language = "sql",
                    code = "SELECT t.id, t.title\nFROM topics t;",
                ),
            ),
            blocks,
        )
    }

    @Test
    fun unclosedFenceConsumesTheRest() {
        val blocks = parseLessonMarkdown(
            """
            ```kotlin
            val answer = 42
            """.trimIndent(),
        )

        assertEquals(
            listOf(LessonBlock.Code(language = "kotlin", code = "val answer = 42")),
            blocks,
        )
    }

    @Test
    fun codeFenceWithoutLanguageHasNullLabel() {
        val blocks = parseLessonMarkdown(
            """
            ```
            plain text
            ```
            """.trimIndent(),
        )

        assertEquals(listOf(LessonBlock.Code(language = null, code = "plain text")), blocks)
    }

    @Test
    fun parsesMentalModelCalloutWithBoldLabel() {
        val blocks = parseLessonMarkdown("> **Mental model:** A table is a set of facts.")

        assertEquals(
            listOf(LessonBlock.Callout(CalloutKind.MentalModel, "A table is a set of facts.")),
            blocks,
        )
    }

    @Test
    fun parsesGotchaCalloutCaseInsensitively() {
        val blocks = parseLessonMarkdown("> GOTCHA: Denormalization can be deliberate.")

        assertEquals(
            listOf(LessonBlock.Callout(CalloutKind.Gotcha, "Denormalization can be deliberate.")),
            blocks,
        )
    }

    @Test
    fun otherBlockquotesStayQuotes() {
        val blocks = parseLessonMarkdown("> A plain quotation.")

        assertEquals(listOf(LessonBlock.Quote("A plain quotation.")), blocks)
    }

    @Test
    fun unsupportedSyntaxStaysAsText() {
        val blocks = parseLessonMarkdown(
            """
            | A | B |
            |---|---|

            <div>raw</div>
            """.trimIndent(),
        )

        assertEquals(
            listOf(
                LessonBlock.Paragraph("| A | B | |---|---|"),
                LessonBlock.Paragraph("<div>raw</div>"),
            ),
            blocks,
        )
    }

    @Test
    fun parsesInlineBoldItalicCodeAndLinkLabels() {
        assertEquals(
            listOf(
                InlineSpan("Data ", InlineStyle.Normal),
                InlineSpan("tables", InlineStyle.Bold),
                InlineSpan(" are ", InlineStyle.Normal),
                InlineSpan("composable", InlineStyle.Italic),
                InlineSpan(" via ", InlineStyle.Normal),
                InlineSpan("keys", InlineStyle.Code),
                InlineSpan(" and ", InlineStyle.Normal),
                InlineSpan("docs", InlineStyle.Link),
                InlineSpan(".", InlineStyle.Normal),
            ),
            parseInlineMarkdown("Data **tables** are *composable* via `keys` and [docs](https://example.test)."),
        )
    }

    @Test
    fun unbalancedInlineMarkersStayLiteral() {
        assertEquals(listOf(InlineSpan("**unclosed")), parseInlineMarkdown("**unclosed"))
        assertEquals(listOf(InlineSpan("a *b")), parseInlineMarkdown("a *b"))
        assertEquals(listOf(InlineSpan("a `b")), parseInlineMarkdown("a `b"))
        assertEquals(listOf(InlineSpan("a [b](c")), parseInlineMarkdown("a [b](c"))
    }

    @Test
    fun sampleLessonContentParsesEverySupportedBlock() {
        val blocks = parseLessonMarkdown(sampleContent())

        assertTrue(blocks.any { it is LessonBlock.Heading })
        assertTrue(blocks.any { it is LessonBlock.Paragraph })
        assertTrue(blocks.any { it is LessonBlock.Callout && it.kind == CalloutKind.MentalModel })
        assertTrue(blocks.any { it is LessonBlock.Callout && it.kind == CalloutKind.Gotcha })
        assertTrue(blocks.any { it is LessonBlock.Code && it.language == "sql" })
    }

    private fun sampleContent() = """
        ## Why relational?

        A relational database stores data in **tables** made of rows and columns.

        > Mental model: A table is a set of facts; a join combines facts.

        ```sql
        SELECT t.id, t.title
        FROM topics t;
        ```

        > Gotcha: Denormalization is sometimes deliberate.
    """.trimIndent()
}
