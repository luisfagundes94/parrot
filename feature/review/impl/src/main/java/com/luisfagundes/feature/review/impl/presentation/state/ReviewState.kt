package com.luisfagundes.feature.review.impl.presentation.state

import com.luisfagundes.core.common.presentation.arch.state.UiState

internal sealed interface ReviewState : UiState {
    data object Loading : ReviewState

    data class Error(val message: String) : ReviewState

    data object NoSavedWords : ReviewState

    data class Ready(val newCount: Int, val reviewCount: Int) : ReviewState

    data class CaughtUp(val daysUntilNextReview: Int) : ReviewState
}
