package com.luisfagundes.core.dictionary.domain.model

import java.time.Instant

/** Where a word stands in the review schedule. */
data class ReviewProgress(
    val stability: Double,
    val difficulty: Double,
    val dueAt: Instant,
    val lastReviewedAt: Instant,
    val consecutiveCorrect: Int,
)
