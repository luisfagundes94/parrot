package com.luisfagundes.feature.saved.impl.presentation.event

import com.luisfagundes.core.common.presentation.arch.event.UiEvent

internal sealed interface SavedWordEvent : UiEvent {
    data object OnLoad : SavedWordEvent
    data class OnWordClick(val word: String) : SavedWordEvent
    data class OnDeleteWord(val word: String) : SavedWordEvent
    data object OnDeleteAllWords : SavedWordEvent
}
