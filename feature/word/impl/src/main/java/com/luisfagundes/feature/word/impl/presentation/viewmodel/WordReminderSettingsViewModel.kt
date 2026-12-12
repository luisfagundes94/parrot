package com.luisfagundes.feature.word.impl.presentation.viewmodel

import com.luisfagundes.core.common.presentation.arch.viewmodel.ViewModel
import com.luisfagundes.feature.word.api.navigation.WordReminderSettingsKey
import com.luisfagundes.feature.word.impl.domain.speech.ReminderFrequency
import com.luisfagundes.feature.word.impl.presentation.effect.WordReminderSettingsEffect
import com.luisfagundes.feature.word.impl.presentation.event.WordReminderSettingsEvent
import com.luisfagundes.feature.word.impl.presentation.state.WordReminderSettingsState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime

@HiltViewModel(assistedFactory = WordReminderSettingsViewModel.Factory::class)
internal class WordReminderSettingsViewModel @AssistedInject constructor(
    @Assisted val key: WordReminderSettingsKey
) : ViewModel<WordReminderSettingsState, WordReminderSettingsEvent, WordReminderSettingsEffect>(
    initialState = WordReminderSettingsState.Content(
        word = key.word,
        description = key.description
    )
) {
    override fun dispatchEvent(event: WordReminderSettingsEvent) {
        when (event) {
            is WordReminderSettingsEvent.OnBackClick -> sendEffect {
                WordReminderSettingsEffect.NavigateBack
            }
            is WordReminderSettingsEvent.OnRetrySavingReminder -> retrySavingReminder()
            is WordReminderSettingsEvent.OnFrequencySelected -> updateSelectedFrequency(event.frequency)
            is WordReminderSettingsEvent.OnTimeSelected -> updateSelectedTime(event.time)
        }
    }

    private fun retrySavingReminder() {
        setStateOf<WordReminderSettingsState.Content> { currentState ->
            currentState.copy(
                selectedTime = null,
                selectedFrequency = null
            )
        }
    }

    private fun updateSelectedFrequency(frequency: ReminderFrequency) {
        setStateOf<WordReminderSettingsState.Content> { currentState ->
            currentState.copy(selectedFrequency = frequency)
        }
    }

    private fun updateSelectedTime(time: LocalTime) {
        setStateOf<WordReminderSettingsState.Content> { currentState ->
            currentState.copy(selectedTime = time)
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: WordReminderSettingsKey): WordReminderSettingsViewModel
    }
}