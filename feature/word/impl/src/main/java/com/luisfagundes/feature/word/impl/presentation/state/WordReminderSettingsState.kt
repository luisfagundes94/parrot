package com.luisfagundes.feature.word.impl.presentation.state

import com.luisfagundes.core.common.presentation.arch.state.UiState
import com.luisfagundes.feature.word.impl.domain.speech.ReminderFrequency
import java.time.LocalTime

internal sealed interface WordReminderSettingsState : UiState {
    data object Loading : WordReminderSettingsState
    data class Error(val message: String) : WordReminderSettingsState
    data class Content(
        val word: String,
        val description: String,
        val selectedTime: LocalTime? = null,
        val selectedFrequency: ReminderFrequency? = null
    ) : WordReminderSettingsState
}
