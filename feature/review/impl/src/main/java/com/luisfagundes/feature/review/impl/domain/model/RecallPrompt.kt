package com.luisfagundes.feature.review.impl.domain.model

import java.util.Locale

/** A question whose answer is the word itself; [acceptedAnswers] are lowercase. */
internal data class RecallPrompt(
    val definition: String,
    val sentence: String?,
    val acceptedAnswers: Set<String>,
) {
    fun accepts(answer: String): Boolean = answer.trim().lowercase(Locale.ROOT) in acceptedAnswers
}
