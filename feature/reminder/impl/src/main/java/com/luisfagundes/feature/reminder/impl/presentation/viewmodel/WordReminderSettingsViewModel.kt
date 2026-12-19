package com.luisfagundes.feature.reminder.impl.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.luisfagundes.core.common.presentation.arch.viewmodel.ViewModel
import com.luisfagundes.core.common.tools.ResourceProvider
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import com.luisfagundes.feature.reminder.api.model.Reminder
import com.luisfagundes.feature.reminder.api.model.ReminderFrequency
import com.luisfagundes.feature.reminder.api.model.firstOccurrence
import com.luisfagundes.feature.reminder.api.model.toReminder
import com.luisfagundes.feature.reminder.api.navigation.ReminderSettingsNavKey
import com.luisfagundes.feature.reminder.api.schedule.ReminderScheduler
import com.luisfagundes.feature.reminder.impl.R
import com.luisfagundes.feature.reminder.impl.domain.usecase.SetWordReminderUseCase
import com.luisfagundes.feature.reminder.impl.domain.usecase.StopWordReminderUseCase
import com.luisfagundes.feature.reminder.impl.presentation.effect.WordReminderSettingsEffect
import com.luisfagundes.feature.reminder.impl.presentation.event.WordReminderSettingsEvent
import com.luisfagundes.feature.reminder.impl.presentation.state.DefaultReminderTime
import com.luisfagundes.feature.reminder.impl.presentation.state.WordReminderSettingsState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = WordReminderSettingsViewModel.Factory::class)
internal class WordReminderSettingsViewModel @AssistedInject constructor(
    @Assisted val key: ReminderSettingsNavKey,
    private val savedWordRepository: SavedWordRepository,
    private val setWordReminder: SetWordReminderUseCase,
    private val stopWordReminder: StopWordReminderUseCase,
    private val reminderScheduler: ReminderScheduler,
    private val clock: Clock,
    private val resourceProvider: ResourceProvider
) : ViewModel<WordReminderSettingsState, WordReminderSettingsEvent, WordReminderSettingsEffect>(
    initialState = WordReminderSettingsState.Loading
) {
    private var writeJob: Job? = null
    private var activeReminder: Reminder? = null
    private var activeNextRun: ZonedDateTime? = null
    private var contentBeforeError: WordReminderSettingsState.Content? = null

    init {
        load()
    }

    override fun dispatchEvent(event: WordReminderSettingsEvent) {
        when (event) {
            is WordReminderSettingsEvent.OnBackClick -> sendEffect {
                WordReminderSettingsEffect.NavigateBack
            }
            is WordReminderSettingsEvent.OnSaveReminderClick -> saveReminder()
            is WordReminderSettingsEvent.OnTurnOffReminderClick -> turnOffReminder()
            is WordReminderSettingsEvent.OnRetrySavingReminder -> retry()
            is WordReminderSettingsEvent.OnFrequencySelected -> updateSelectedFrequency(event.frequency)
            is WordReminderSettingsEvent.OnTimeSelected -> updateSelectedTime(event.time)
        }
    }

    private fun load() {
        viewModelScope.launch {
            savedWordRepository.getSavedWord(key.word)
                .onSuccess { word ->
                    val reminder = word?.reminder?.toReminder()
                    val nextRun = reminder?.let { reminderScheduler.nextRun(key.word) }
                    activeNextRun = nextRun?.atZone(clock.zone)
                    activeReminder = reminder.takeIf { nextRun != null }
                    setState {
                        WordReminderSettingsState.Content(
                            word = key.word,
                            description = key.description,
                            selectedTime = reminder?.time ?: DefaultReminderTime,
                            selectedFrequency = reminder?.frequency ?: ReminderFrequency.DAILY,
                            hasReminder = reminder != null
                        ).withNextReminder()
                    }
                }
                .onFailure { showError() }
        }
    }

    private fun saveReminder() {
        val content = getCurrentState() as? WordReminderSettingsState.Content ?: return
        val reminder = content.selectedReminder()
        if (reminder == activeReminder) {
            sendEffect { WordReminderSettingsEffect.ReminderSaved(reminder) }
            return
        }
        val word = SavedWord(
            text = key.word,
            partOfSpeech = key.partOfSpeech,
            definition = key.description
        )
        write(content, WordReminderSettingsEffect.ReminderSaved(reminder)) {
            setWordReminder(word, reminder)
        }
    }

    private fun turnOffReminder() {
        val content = getCurrentState() as? WordReminderSettingsState.Content ?: return
        write(content, WordReminderSettingsEffect.ReminderTurnedOff) {
            stopWordReminder(key.word)
        }
    }

    private fun write(
        content: WordReminderSettingsState.Content,
        successEffect: WordReminderSettingsEffect,
        operation: suspend () -> Result<Unit>
    ) {
        if (writeJob?.isActive == true) return
        writeJob = viewModelScope.launch {
            operation()
                .onSuccess { sendEffect { successEffect } }
                .onFailure {
                    contentBeforeError = content
                    showError()
                }
        }
    }

    private fun showError() {
        val message = resourceProvider.getString(R.string.something_went_wrong)
        setState { WordReminderSettingsState.Error(message) }
    }

    private fun retry() {
        val content = contentBeforeError
        if (content != null) {
            setState { content }
        } else {
            setState { WordReminderSettingsState.Loading }
            load()
        }
    }

    private fun updateSelectedFrequency(frequency: ReminderFrequency) {
        setStateOf<WordReminderSettingsState.Content> { currentState ->
            currentState.copy(selectedFrequency = frequency).withNextReminder()
        }
    }

    private fun updateSelectedTime(time: LocalTime) {
        setStateOf<WordReminderSettingsState.Content> { currentState ->
            currentState.copy(selectedTime = time).withNextReminder()
        }
    }

    private fun WordReminderSettingsState.Content.selectedReminder() =
        Reminder(selectedFrequency, selectedTime)

    private fun WordReminderSettingsState.Content.withNextReminder(): WordReminderSettingsState.Content {
        val reminder = selectedReminder()
        val next = if (reminder == activeReminder) {
            activeNextRun
        } else {
            reminder.firstOccurrence(ZonedDateTime.now(clock))
        }
        return copy(nextReminder = next)
    }

    @AssistedFactory
    interface Factory {
        fun create(key: ReminderSettingsNavKey): WordReminderSettingsViewModel
    }
}
