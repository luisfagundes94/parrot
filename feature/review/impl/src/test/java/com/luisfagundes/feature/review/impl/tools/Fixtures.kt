package com.luisfagundes.feature.review.impl.tools

import com.luisfagundes.core.dictionary.domain.model.fakeWord
import com.luisfagundes.core.dictionary.domain.model.Definition
import com.luisfagundes.core.dictionary.domain.model.ChosenDefinition
import com.luisfagundes.core.dictionary.domain.model.ReviewProgress
import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import com.luisfagundes.core.dictionary.domain.model.Word
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

internal val now: Instant = Instant.parse("2026-03-10T12:00:00Z")

internal val fixedClock: Clock = Clock.fixed(now, ZoneOffset.UTC)

internal fun reviewWord(
    text: String,
    dueIn: Duration? = null,
    consecutiveCorrect: Int = 0,
    definition: String = "Meaning of $text.",
    example: String? = null,
) = ReviewWord(
    word = fakeWord.copy(
        text = text,
        chosen = ChosenDefinition("noun", Definition(definition, example)),
    ),
    progress = dueIn?.let {
        ReviewProgress(
            stability = 3.0,
            difficulty = 5.0,
            dueAt = now + it,
            lastReviewedAt = now - Duration.ofDays(3),
            consecutiveCorrect = consecutiveCorrect,
        )
    },
)
