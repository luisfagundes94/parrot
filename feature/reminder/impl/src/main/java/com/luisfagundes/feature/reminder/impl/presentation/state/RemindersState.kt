package com.luisfagundes.feature.reminder.impl.presentation.state

import com.luisfagundes.core.common.presentation.arch.state.UiState
import com.luisfagundes.core.dictionary.domain.model.Reminder
import java.time.ZonedDateTime

internal sealed interface RemindersState : UiState {
    data object Loading : RemindersState

    data class Error(val message: String) : RemindersState

    /** An empty [reminders] list is the empty state. */
    data class Content(val reminders: List<WordReminderUi> = emptyList()) : RemindersState
}

internal data class WordReminderUi(
    val word: String,
    val partOfSpeech: String,
    val definition: String,
    val reminder: Reminder,
    val nextRun: ZonedDateTime? = null,
)
