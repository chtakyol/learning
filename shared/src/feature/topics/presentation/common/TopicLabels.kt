package com.cihatakyol.learning.feature.topics.presentation.common

import kotlin.math.roundToInt
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

private val monthShortNames = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

internal fun masteryLabel(mastery: Double?): String =
    mastery?.let { "${(it * 100).roundToInt()}%" } ?: "—"

internal fun lastStudiedLabel(
    lastStudiedAt: Instant?,
    now: Instant,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): String {
    if (lastStudiedAt == null) return "Not studied yet"

    val days = (now - lastStudiedAt).inWholeDays
    return when {
        days <= 0L -> "last studied today"
        days == 1L -> "last studied 1d ago"
        days < 7L -> "last studied ${days}d ago"
        else -> {
            val date = lastStudiedAt.toLocalDateTime(timeZone).date
            "last studied ${date.day} ${monthShortNames[date.month.ordinal]}"
        }
    }
}
