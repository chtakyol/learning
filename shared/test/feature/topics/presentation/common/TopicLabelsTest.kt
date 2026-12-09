package com.cihatakyol.learning.feature.topics.presentation.common

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class TopicLabelsTest {

    private val now = Instant.parse("2026-12-05T12:00:00Z")

    @Test
    fun formatsMasteryAsPercentage() {
        assertEquals("76%", masteryLabel(0.76))
    }

    @Test
    fun unknownMasteryUsesPlaceholder() {
        assertEquals("—", masteryLabel(null))
    }

    @Test
    fun neverStudiedUsesExplicitLabel() {
        assertEquals("Not studied yet", lastStudiedLabel(null, now))
    }

    @Test
    fun studiesWithinAWeekUseRelativeDays() {
        val lastStudied = Instant.parse("2026-12-03T09:00:00Z")

        assertEquals("last studied 2d ago", lastStudiedLabel(lastStudied, now, TimeZone.UTC))
    }

    @Test
    fun olderStudyDatesUseDayAndShortMonth() {
        val lastStudied = Instant.parse("2026-11-12T10:00:00Z")

        assertEquals("last studied 12 Nov", lastStudiedLabel(lastStudied, now, TimeZone.UTC))
    }
}
