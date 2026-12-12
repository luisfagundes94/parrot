package com.luisfagundes.feature.word.impl.presentation.state

import com.luisfagundes.core.common.presentation.arch.state.UiState

internal sealed interface WordReminderSettingsState : UiState {
    data object Loading : WordReminderSettingsState
    data class Content(val word: String, val description: String) : WordReminderSettingsState
    data class Error(val message: String) : WordReminderSettingsState
}
