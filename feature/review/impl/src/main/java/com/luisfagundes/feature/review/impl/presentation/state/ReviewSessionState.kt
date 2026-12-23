package com.luisfagundes.feature.review.impl.presentation.state

import com.luisfagundes.core.common.presentation.arch.state.UiState
import com.luisfagundes.feature.review.impl.domain.model.RecallPrompt
import com.luisfagundes.feature.review.impl.domain.model.ReviewStage

internal sealed interface ReviewSessionState : UiState {
    data object Loading : ReviewSessionState

    data class Error(val message: String) : ReviewSessionState

    data class Question(
        val card: ReviewCard,
        val completed: Int,
        val total: Int,
    ) : ReviewSessionState

    data class Summary(
        val reviewed: Int,
        val remembered: Int,
        val toPractice: List<String>,
        val hasMore: Boolean,
    ) : ReviewSessionState
}

/** [turn] changes with every card shown, even when the same word comes back. */
internal data class ReviewCard(
    val turn: Int,
    val word: String,
    val partOfSpeech: String,
    val definition: String,
    val example: String?,
    val stage: ReviewStage,
    val prompt: RecallPrompt,
    val isRevealed: Boolean = false,
    val isCorrect: Boolean? = null,
)
