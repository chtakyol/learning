package com.cihatakyol.learning.feature.topics.data

import com.cihatakyol.learning.feature.topics.domain.LessonDetail

internal fun LessonDetailDto.toDomain(): LessonDetail = LessonDetail(
    id = id,
    title = title,
    contentMd = contentMd,
    topicId = topic.id,
    topicTitle = topic.title,
    moduleId = module.id,
    moduleTitle = module.title,
    questionCount = questionCount,
    status = lessonStatusOf(status),
    lastViewedAt = parseInstantOrNull(progress?.lastViewedAt),
    completedAt = parseInstantOrNull(progress?.completedAt),
)
