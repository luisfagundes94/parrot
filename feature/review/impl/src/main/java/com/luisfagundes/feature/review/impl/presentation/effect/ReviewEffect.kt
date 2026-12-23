package com.luisfagundes.feature.review.impl.presentation.effect

import com.luisfagundes.core.common.presentation.arch.effect.UiEffect

internal sealed interface ReviewEffect : UiEffect {
    data object NavigateToSession : ReviewEffect
    data object NavigateToSearch : ReviewEffect
}
