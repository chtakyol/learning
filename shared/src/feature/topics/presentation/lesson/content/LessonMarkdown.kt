package com.cihatakyol.learning.feature.topics.presentation.lesson.content

sealed interface LessonBlock {
    data class Heading(val level: Int, val text: String) : LessonBlock
    data class Paragraph(val text: String) : LessonBlock
    data class BulletList(val items: List<String>) : LessonBlock
    data class OrderedList(val items: List<String>) : LessonBlock
    data class Code(val language: String?, val code: String) : LessonBlock
    data class Callout(val kind: CalloutKind, val text: String) : LessonBlock
    data class Quote(val text: String) : LessonBlock
}

enum class CalloutKind(val label: String) {
    MentalModel("Mental model"),
    Gotcha("Gotcha"),
}

enum class InlineStyle {
    Normal,
    Bold,
    Italic,
    Code,
    Link,
}

data class InlineSpan(
    val text: String,
    val style: InlineStyle = InlineStyle.Normal,
)

private val headingRegex = Regex("""^(#{1,6})\s+(.*)$""")
private val bulletItemRegex = Regex("""^\s*[-*+]\s+(.*)$""")
private val orderedItemRegex = Regex("""^\s*\d+[.)]\s+(.*)$""")
private val calloutRegex = Regex(
    """^\*{0,2}(mental model|gotcha)\*{0,2}\s*:\s*(.*)$""",
    RegexOption.IGNORE_CASE,
)

/** Parses the Markdown subset used by lesson bodies into renderable blocks. */
fun parseLessonMarkdown(markdown: String): List<LessonBlock> {
    if (markdown.isBlank()) return emptyList()

    val lines = markdown.replace("\r\n", "\n").replace('\r', '\n').split('\n')
    val blocks = mutableListOf<LessonBlock>()
    var index = 0

    while (index < lines.size) {
        val line = lines[index]
        val trimmed = line.trim()

        when {
            trimmed.isEmpty() -> index++

            trimmed.startsWith("```") -> {
                val language = trimmed.removePrefix("```").trim().ifBlank { null }
                val codeLines = mutableListOf<String>()
                index++
                while (index < lines.size && !lines[index].trim().startsWith("```")) {
                    codeLines += lines[index]
                    index++
                }
                if (index < lines.size) index++
                blocks += LessonBlock.Code(language = language, code = codeLines.joinToString("\n"))
            }

            line.trimStart().startsWith(">") -> {
                val quoteLines = mutableListOf<String>()
                while (index < lines.size && lines[index].trimStart().startsWith(">")) {
                    quoteLines += lines[index].trimStart().removePrefix(">").trim()
                    index++
                }
                val text = quoteLines.filter { it.isNotEmpty() }.joinToString(" ")
                val callout = calloutRegex.matchEntire(text)
                if (callout != null) {
                    val kind = if (callout.groupValues[1].equals("gotcha", ignoreCase = true)) {
                        CalloutKind.Gotcha
                    } else {
                        CalloutKind.MentalModel
                    }
                    // Handle labels wrapped as **Mental model:** by dropping the closing marker.
                    val calloutText = callout.groupValues[2]
                        .trim()
                        .removePrefix("**")
                        .removePrefix("*")
                        .trim()
                    blocks += LessonBlock.Callout(kind = kind, text = calloutText)
                } else {
                    blocks += LessonBlock.Quote(text = text)
                }
            }

            headingRegex.matches(line) -> {
                val match = headingRegex.matchEntire(line)!!
                val text = match.groupValues[2].trimEnd('#').trimEnd()
                blocks += LessonBlock.Heading(level = match.groupValues[1].length, text = text)
                index++
            }

            bulletItemRegex.matches(line) -> {
                val items = mutableListOf<String>()
                while (index < lines.size) {
                    val match = bulletItemRegex.matchEntire(lines[index]) ?: break
                    items += match.groupValues[1].trim()
                    index++
                }
                blocks += LessonBlock.BulletList(items = items)
            }

            orderedItemRegex.matches(line) -> {
                val items = mutableListOf<String>()
                while (index < lines.size) {
                    val match = orderedItemRegex.matchEntire(lines[index]) ?: break
                    items += match.groupValues[1].trim()
                    index++
                }
                blocks += LessonBlock.OrderedList(items = items)
            }

            else -> {
                val paragraphLines = mutableListOf<String>()
                while (index < lines.size && lines[index].isNotBlank() && !startsBlock(lines[index])) {
                    paragraphLines += lines[index].trim()
                    index++
                }
                // A block starter that reached this branch would otherwise stall the loop.
                if (paragraphLines.isEmpty()) {
                    paragraphLines += trimmed
                    index++
                }
                blocks += LessonBlock.Paragraph(text = paragraphLines.joinToString(" "))
            }
        }
    }

    return blocks
}

private fun startsBlock(line: String): Boolean {
    val trimmed = line.trim()
    return trimmed.startsWith("```") ||
        line.trimStart().startsWith(">") ||
        headingRegex.matches(line) ||
        bulletItemRegex.matches(line) ||
        orderedItemRegex.matches(line)
}

/** Parses inline emphasis, code, and link labels. Unbalanced markers stay literal. */
fun parseInlineMarkdown(text: String): List<InlineSpan> {
    if (text.isEmpty()) return emptyList()

    val spans = mutableListOf<InlineSpan>()
    val plain = StringBuilder()
    var index = 0

    fun flushPlain() {
        if (plain.isNotEmpty()) {
            spans += InlineSpan(plain.toString())
            plain.clear()
        }
    }

    while (index < text.length) {
        when {
            text[index] == '`' -> {
                val close = text.indexOf('`', startIndex = index + 1)
                if (close == -1) {
                    plain.append(text[index])
                    index++
                } else {
                    flushPlain()
                    spans += InlineSpan(text.substring(index + 1, close), InlineStyle.Code)
                    index = close + 1
                }
            }

            text.startsWith("**", index) -> {
                val close = text.indexOf("**", startIndex = index + 2)
                if (close == -1) {
                    plain.append(text[index])
                    index++
                } else {
                    flushPlain()
                    spans += InlineSpan(text.substring(index + 2, close), InlineStyle.Bold)
                    index = close + 2
                }
            }

            text[index] == '[' -> {
                val labelEnd = text.indexOf(']', startIndex = index + 1)
                val urlEnd = if (labelEnd != -1 && labelEnd + 1 < text.length && text[labelEnd + 1] == '(') {
                    text.indexOf(')', startIndex = labelEnd + 2)
                } else {
                    -1
                }
                if (labelEnd == -1 || urlEnd == -1) {
                    plain.append(text[index])
                    index++
                } else {
                    flushPlain()
                    spans += InlineSpan(text.substring(index + 1, labelEnd), InlineStyle.Link)
                    index = urlEnd + 1
                }
            }

            text[index] == '*' -> {
                val close = text.indexOf('*', startIndex = index + 1)
                if (close == -1) {
                    plain.append(text[index])
                    index++
                } else {
                    flushPlain()
                    spans += InlineSpan(text.substring(index + 1, close), InlineStyle.Italic)
                    index = close + 1
                }
            }

            else -> {
                plain.append(text[index])
                index++
            }
        }
    }

    flushPlain()
    return spans
}
