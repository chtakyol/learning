package com.cihatakyol.learning.feature.topics.data

import com.cihatakyol.learning.feature.topics.domain.Lesson
import com.cihatakyol.learning.feature.topics.domain.LessonStatus
import com.cihatakyol.learning.feature.topics.domain.TopicDetail
import com.cihatakyol.learning.feature.topics.domain.TopicModule

internal fun TopicDetailDto.toDomain(): TopicDetail = TopicDetail(
    id = id,
    title = title,
    description = description,
    mastery = mastery,
    completed = coverage.completed,
    total = coverage.total,
    ratio = coverage.ratio,
    lastStudiedAt = parseInstantOrNull(lastStudiedAt),
    modules = modules.map(ModuleDto::toDomain),
)

internal fun ModuleDto.toDomain(): TopicModule = TopicModule(
    id = id,
    title = title,
    lessonCount = lessonCount,
    completedCount = completedCount,
    mastery = mastery,
    lessons = lessons.map(LessonDto::toDomain),
)

internal fun LessonDto.toDomain(): Lesson = Lesson(
    id = id,
    title = title,
    status = lessonStatusOf(status),
)

private val knownLessonStatuses = setOf(
    "not_started",
    "studied",
    "quizzed",
    "has_mistakes",
    "needs_review",
    "review",
)

internal fun lessonStatusOf(value: String): LessonStatus = when (value.lowercase()) {
    "not_started" -> LessonStatus.NotStarted
    "studied" -> LessonStatus.Studied
    "quizzed" -> LessonStatus.Quizzed
    "has_mistakes", "needs_review", "review" -> LessonStatus.NeedsReview
    else -> LessonStatus.NotStarted
}

internal fun isKnownLessonStatus(value: String): Boolean = value.lowercase() in knownLessonStatuses
