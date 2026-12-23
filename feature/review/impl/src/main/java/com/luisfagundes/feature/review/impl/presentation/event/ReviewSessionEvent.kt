package com.luisfagundes.feature.review.impl.presentation.event

import com.luisfagundes.core.common.presentation.arch.event.UiEvent

internal sealed interface ReviewSessionEvent : UiEvent {
    data object OnLoad : ReviewSessionEvent
    data object OnRevealClick : ReviewSessionEvent
    data object OnRememberedClick : ReviewSessionEvent
    data object OnForgotClick : ReviewSessionEvent
    data class OnCheckClick(val answer: String) : ReviewSessionEvent
    data object OnContinueClick : ReviewSessionEvent
    data object OnOverrideClick : ReviewSessionEvent
    data object OnPlayAudioClick : ReviewSessionEvent
    data object OnPracticeMoreClick : ReviewSessionEvent
    data class OnWordClick(val word: String) : ReviewSessionEvent
    data object OnCloseClick : ReviewSessionEvent
}
