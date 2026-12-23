package com.luisfagundes.feature.reminder.impl.presentation.event

import com.luisfagundes.core.common.presentation.arch.event.UiEvent
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.feature.reminder.impl.presentation.state.DefinitionUi
import java.time.LocalTime

internal sealed interface WordReminderSettingsEvent : UiEvent {
    data object OnBackClick : WordReminderSettingsEvent
    data object OnSaveReminderClick : WordReminderSettingsEvent
    data object OnRetrySavingReminder : WordReminderSettingsEvent
    data object OnTurnOffReminderClick : WordReminderSettingsEvent
    data class OnFrequencySelected(val frequency: ReminderFrequency) : WordReminderSettingsEvent
    data class OnTimeSelected(val time: LocalTime) : WordReminderSettingsEvent
    data class OnDefinitionSelected(val definition: DefinitionUi) : WordReminderSettingsEvent
}
