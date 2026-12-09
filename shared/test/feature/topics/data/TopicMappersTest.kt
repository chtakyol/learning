package com.cihatakyol.learning.feature.topics.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class TopicMappersTest {

    private val dto = TopicDto(
        id = "a0000000-0000-4000-8000-000000000001",
        title = "Relational Database",
        description = "Tables, keys, SQL, normalization, and transactions.",
        mastery = 0.76,
        coverage = CoverageDto(completed = 3, total = 6, ratio = 0.5),
        lastStudiedAt = "2026-12-01T10:00:00Z",
    )

    @Test
    fun mapsEveryFieldIncludingOrder() {
        val entity = dto.toEntity(sortIndex = 4)

        assertEquals(dto.id, entity.id)
        assertEquals(dto.title, entity.title)
        assertEquals(dto.description, entity.description)
        assertEquals(dto.mastery, entity.mastery)
        assertEquals(3, entity.coverageCompleted)
        assertEquals(6, entity.coverageTotal)
        assertEquals(0.5, entity.coverageRatio)
        assertEquals(Instant.parse("2026-12-01T10:00:00Z").toEpochMilliseconds(), entity.lastStudiedAtEpochMillis)
        assertEquals(4, entity.sortIndex)

        val domain = entity.toDomain()
        assertEquals(0.76, domain.mastery)
        assertEquals(3, domain.completed)
        assertEquals(6, domain.total)
        assertEquals(0.5, domain.ratio)
        assertEquals(Instant.parse("2026-12-01T10:00:00Z"), domain.lastStudiedAt)
    }

    @Test
    fun nullMasteryAndDateStayNull() {
        val entity = dto.copy(mastery = null, lastStudiedAt = null).toEntity(sortIndex = 0)

        assertNull(entity.mastery)
        assertNull(entity.lastStudiedAtEpochMillis)
        assertNull(entity.toDomain().mastery)
        assertNull(entity.toDomain().lastStudiedAt)
    }

    @Test
    fun invalidDateBecomesNullInsteadOfFailing() {
        val entity = dto.copy(lastStudiedAt = "not-an-instant").toEntity(sortIndex = 0)

        assertNull(entity.lastStudiedAtEpochMillis)
    }
}
