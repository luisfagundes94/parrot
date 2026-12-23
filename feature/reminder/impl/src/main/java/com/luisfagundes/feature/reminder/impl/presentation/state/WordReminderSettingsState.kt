package com.luisfagundes.feature.reminder.impl.presentation.state

import com.luisfagundes.core.common.presentation.arch.state.UiState
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.core.dictionary.domain.model.Word
import java.time.LocalTime
import java.time.ZonedDateTime

internal val DefaultReminderTime: LocalTime = LocalTime.of(9, 0)

internal sealed interface WordReminderSettingsState : UiState {
    data object Loading : WordReminderSettingsState
    data class Error(val message: String) : WordReminderSettingsState
    data class Content(
        val word: Word,
        val selectedTime: LocalTime = DefaultReminderTime,
        val selectedFrequency: ReminderFrequency = ReminderFrequency.DAILY,
        val nextReminder: ZonedDateTime? = null
    ) : WordReminderSettingsState
}
