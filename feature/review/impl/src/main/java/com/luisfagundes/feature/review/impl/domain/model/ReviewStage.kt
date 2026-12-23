package com.luisfagundes.feature.review.impl.domain.model

import com.luisfagundes.core.dictionary.domain.model.ReviewWord

private const val CORRECT_ANSWERS_TO_RECALL = 2

internal enum class ReviewStage {
    /** The word is shown and the learner remembers its meaning. */
    RECOGNITION,

    /** The meaning is shown and the learner types the word. */
    RECALL,
}

// Without a definition there is nothing to recall the word from.
internal val ReviewWord.stage: ReviewStage
    get() = if (
        (progress?.consecutiveCorrect ?: 0) >= CORRECT_ANSWERS_TO_RECALL &&
        word.definition.isNotBlank()
    ) {
        ReviewStage.RECALL
    } else {
        ReviewStage.RECOGNITION
    }
