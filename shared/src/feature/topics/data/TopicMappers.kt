package com.cihatakyol.learning.feature.topics.data

import com.cihatakyol.learning.feature.topics.domain.Topic
import kotlin.time.Instant

internal fun parseInstantOrNull(value: String?): Instant? =
    value?.let { raw -> runCatching { Instant.parse(raw) }.getOrNull() }

internal fun TopicDto.toEntity(sortIndex: Int): TopicEntity = TopicEntity(
    id = id,
    title = title,
    description = description,
    mastery = mastery,
    coverageCompleted = coverage.completed,
    coverageTotal = coverage.total,
    coverageRatio = coverage.ratio,
    lastStudiedAtEpochMillis = parseInstantOrNull(lastStudiedAt)?.toEpochMilliseconds(),
    sortIndex = sortIndex,
)

internal fun TopicEntity.toDomain(): Topic = Topic(
    id = id,
    title = title,
    description = description,
    mastery = mastery,
    completed = coverageCompleted,
    total = coverageTotal,
    ratio = coverageRatio,
    lastStudiedAt = lastStudiedAtEpochMillis?.let(Instant::fromEpochMilliseconds),
)
