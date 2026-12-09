package com.cihatakyol.learning.feature.topics.data

import com.cihatakyol.learning.feature.topics.domain.LessonStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class LessonDetailMappersTest {

    private val dto = LessonDetailDto(
        id = "a0000000-0000-4000-8000-000000000201",
        title = "What is a Relational Database?",
        contentMd = "## Why relational?\n\nA table stores data.",
        topic = LessonRefDto(
            id = "a0000000-0000-4000-8000-000000000001",
            title = "Relational Database",
        ),
        module = LessonRefDto(
            id = "a0000000-0000-4000-8000-000000000101",
            title = "Foundations",
        ),
        questionCount = 3,
        progress = LessonProgressDto(
            lastViewedAt = "2026-12-01T09:00:00Z",
            completedAt = "2026-12-01T10:00:00Z",
        ),
        status = "studied",
    )

    @Test
    fun mapsLessonFieldsAndFlattensContext() {
        val lesson = dto.toDomain()

        assertEquals(dto.id, lesson.id)
        assertEquals(dto.title, lesson.title)
        assertEquals(dto.contentMd, lesson.contentMd)
        assertEquals("a0000000-0000-4000-8000-000000000001", lesson.topicId)
        assertEquals("Relational Database", lesson.topicTitle)
        assertEquals("a0000000-0000-4000-8000-000000000101", lesson.moduleId)
        assertEquals("Foundations", lesson.moduleTitle)
        assertEquals(3, lesson.questionCount)
        assertEquals(LessonStatus.Studied, lesson.status)
        assertEquals(Instant.parse("2026-12-01T09:00:00Z"), lesson.lastViewedAt)
        assertEquals(Instant.parse("2026-12-01T10:00:00Z"), lesson.completedAt)
    }

    @Test
    fun nullProgressKeepsTimestampsNull() {
        val lesson = dto.copy(progress = null).toDomain()

        assertNull(lesson.lastViewedAt)
        assertNull(lesson.completedAt)
    }

    @Test
    fun unknownStatusFallsBackToNotStarted() {
        assertEquals(LessonStatus.NotStarted, dto.copy(status = "something_new").toDomain().status)
    }

    @Test
    fun mistakeAliasesMapToNeedsReview() {
        assertEquals(LessonStatus.NeedsReview, dto.copy(status = "has_mistakes").toDomain().status)
        assertEquals(LessonStatus.NeedsReview, dto.copy(status = "needs_review").toDomain().status)
        assertEquals(LessonStatus.NeedsReview, dto.copy(status = "review").toDomain().status)
    }

    @Test
    fun invalidTimestampsBecomeNull() {
        val lesson = dto.copy(
            progress = LessonProgressDto(lastViewedAt = "not-an-instant", completedAt = "also-bad"),
        ).toDomain()

        assertNull(lesson.lastViewedAt)
        assertNull(lesson.completedAt)
    }

    @Test
    fun blankContentAndMissingProgressStayValid() {
        val lesson = dto.copy(contentMd = "", progress = null).toDomain()

        assertEquals("", lesson.contentMd)
        assertEquals(3, lesson.questionCount)
    }
}
