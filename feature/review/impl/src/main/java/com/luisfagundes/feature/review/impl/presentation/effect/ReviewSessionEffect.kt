package com.luisfagundes.feature.review.impl.presentation.effect

import com.luisfagundes.core.common.presentation.arch.effect.UiEffect

internal sealed interface ReviewSessionEffect : UiEffect {
    data object NavigateBack : ReviewSessionEffect
    data class NavigateToWordDetail(val word: String) : ReviewSessionEffect
    data class ShowMessage(val message: String) : ReviewSessionEffect
}
