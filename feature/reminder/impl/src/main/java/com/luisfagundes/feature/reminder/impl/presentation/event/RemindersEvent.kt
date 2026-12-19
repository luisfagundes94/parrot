package com.luisfagundes.feature.reminder.impl.presentation.event

import com.luisfagundes.core.common.presentation.arch.event.UiEvent
import com.luisfagundes.feature.reminder.impl.presentation.state.WordReminderUi

internal sealed interface RemindersEvent : UiEvent {
    data object OnLoad : RemindersEvent
    data class OnReminderClick(val reminder: WordReminderUi) : RemindersEvent
    data class OnDeleteReminder(val word: String) : RemindersEvent
    data object OnDeleteAllReminders : RemindersEvent
}
