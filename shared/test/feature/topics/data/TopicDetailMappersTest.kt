package com.cihatakyol.learning.feature.topics.data

import com.cihatakyol.learning.feature.topics.domain.LessonStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class TopicDetailMappersTest {

    private val dto = TopicDetailDto(
        id = "a0000000-0000-4000-8000-000000000001",
        title = "Relational Database",
        description = "Tables, keys, SQL, normalization, and transactions.",
        mastery = 0.76,
        coverage = CoverageDto(completed = 3, total = 6, ratio = 0.5),
        lastStudiedAt = "2026-12-01T10:00:00Z",
        modules = listOf(
            ModuleDto(
                id = "module-1",
                title = "Foundations",
                lessonCount = 2,
                completedCount = 1,
                mastery = 0.5,
                lessons = listOf(
                    LessonDto(
                        id = "lesson-1",
                        title = "What is a Relational Database?",
                        status = "studied",
                        lastViewedAt = "2026-12-01T09:00:00Z",
                        completedAt = "2026-12-01T10:00:00Z",
                    ),
                    LessonDto(
                        id = "lesson-2",
                        title = "Tables, Rows, and Keys",
                        status = "not_started",
                    ),
                ),
            ),
        ),
    )

    @Test
    fun mapsTopicModuleAndLessonFields() {
        val detail = dto.toDomain()

        assertEquals(dto.id, detail.id)
        assertEquals(dto.title, detail.title)
        assertEquals(dto.description, detail.description)
        assertEquals(0.76, detail.mastery)
        assertEquals(3, detail.completed)
        assertEquals(6, detail.total)
        assertEquals(0.5, detail.ratio)
        assertEquals(Instant.parse("2026-12-01T10:00:00Z"), detail.lastStudiedAt)

        val module = detail.modules.single()
        assertEquals("module-1", module.id)
        assertEquals("Foundations", module.title)
        assertEquals(2, module.lessonCount)
        assertEquals(1, module.completedCount)
        assertEquals(0.5, module.mastery)

        assertEquals(2, module.lessons.size)
        assertEquals(LessonStatus.Studied, module.lessons[0].status)
        assertEquals(LessonStatus.NotStarted, module.lessons[1].status)
    }

    @Test
    fun nullMasteryAndDateStayNull() {
        val detail = dto.copy(mastery = null, lastStudiedAt = null).toDomain()

        assertNull(detail.mastery)
        assertNull(detail.lastStudiedAt)
    }

    @Test
    fun invalidDateBecomesNull() {
        val detail = dto.copy(lastStudiedAt = "not-an-instant").toDomain()

        assertNull(detail.lastStudiedAt)
    }

    @Test
    fun unknownStatusFallsBackToNotStarted() {
        val lesson = dto.modules.single().lessons.first().copy(status = "something_new")

        assertEquals(LessonStatus.NotStarted, lesson.toDomain().status)
    }

    @Test
    fun mistakeStatusAliasesMapToNeedsReview() {
        val lesson = dto.modules.single().lessons.first()

        assertEquals(LessonStatus.NeedsReview, lesson.copy(status = "has_mistakes").toDomain().status)
        assertEquals(LessonStatus.NeedsReview, lesson.copy(status = "needs_review").toDomain().status)
        assertEquals(LessonStatus.NeedsReview, lesson.copy(status = "review").toDomain().status)
    }

    @Test
    fun emptyModulesMapToEmptyList() {
        assertEquals(emptyList(), dto.copy(modules = emptyList()).toDomain().modules)
    }
}
