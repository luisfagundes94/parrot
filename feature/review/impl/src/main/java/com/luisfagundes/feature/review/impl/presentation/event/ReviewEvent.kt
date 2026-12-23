package com.luisfagundes.feature.review.impl.presentation.event

import com.luisfagundes.core.common.presentation.arch.event.UiEvent

internal sealed interface ReviewEvent : UiEvent {
    data object OnLoad : ReviewEvent
    data object OnStartClick : ReviewEvent
    data object OnSearchClick : ReviewEvent
}
