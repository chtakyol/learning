package com.cihatakyol.learning.feature.topics.domain

import kotlin.time.Instant

data class Topic(
    val id: String,
    val title: String,
    val description: String,
    val mastery: Double?,
    val completed: Int,
    val total: Int,
    val ratio: Double,
    val lastStudiedAt: Instant?,
)
