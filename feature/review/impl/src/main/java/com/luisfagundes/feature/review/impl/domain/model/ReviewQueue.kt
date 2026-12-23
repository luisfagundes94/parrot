package com.luisfagundes.feature.review.impl.domain.model

import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import java.time.Instant

/** The words of the next session and, for the ones not due yet, when the first of them will be. */
internal data class ReviewQueue(
    val words: List<ReviewWord>,
    val nextDueAt: Instant?,
)
