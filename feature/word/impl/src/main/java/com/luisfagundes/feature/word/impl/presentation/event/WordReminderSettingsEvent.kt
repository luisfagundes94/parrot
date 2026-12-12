package com.luisfagundes.feature.word.impl.presentation.event

import com.luisfagundes.core.common.presentation.arch.event.UiEvent

internal sealed interface WordReminderSettingsEvent : UiEvent {
    data object OnRetrySettingReminder : WordReminderSettingsEvent
}
