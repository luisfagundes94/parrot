package com.luisfagundes.feature.word.impl.presentation.effect

import com.luisfagundes.core.common.presentation.arch.effect.UiEffect
import com.luisfagundes.feature.word.impl.domain.model.Reminder

internal sealed interface WordReminderSettingsEffect : UiEffect {
    data object NavigateBack : WordReminderSettingsEffect
    data class ReminderSaved(val reminder: Reminder) : WordReminderSettingsEffect
    data object ReminderTurnedOff : WordReminderSettingsEffect
}
