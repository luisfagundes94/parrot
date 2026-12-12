package com.luisfagundes.feature.word.impl.presentation.viewmodel

import com.luisfagundes.core.common.presentation.arch.viewmodel.ViewModel
import com.luisfagundes.feature.word.api.navigation.WordReminderSettingsKey
import com.luisfagundes.feature.word.impl.presentation.effect.WordReminderSettingsEffect
import com.luisfagundes.feature.word.impl.presentation.event.WordReminderSettingsEvent
import com.luisfagundes.feature.word.impl.presentation.state.WordReminderSettingsState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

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
        TODO("Not yet implemented")
    }

    @AssistedFactory
    interface Factory {
        fun create(key: WordReminderSettingsKey): WordReminderSettingsViewModel
    }
}