package com.luisfagundes.feature.reminder.impl.presentation.effect

import com.luisfagundes.core.common.presentation.arch.effect.UiEffect

internal sealed interface RemindersEffect : UiEffect {
    data class NavigateToReminderSettings(
        val word: String,
        val partOfSpeech: String,
        val description: String
    ) : RemindersEffect

    data class ShowMessage(val message: String) : RemindersEffect
}
