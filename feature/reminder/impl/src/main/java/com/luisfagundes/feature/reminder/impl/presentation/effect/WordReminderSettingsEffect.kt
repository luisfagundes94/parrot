package com.luisfagundes.feature.reminder.impl.presentation.effect

import com.luisfagundes.core.common.presentation.arch.effect.UiEffect
import com.luisfagundes.core.dictionary.domain.model.Reminder

internal sealed interface WordReminderSettingsEffect : UiEffect {
    data object NavigateBack : WordReminderSettingsEffect
    data class ReminderSaved(val reminder: Reminder) : WordReminderSettingsEffect
    data object ReminderTurnedOff : WordReminderSettingsEffect
}
