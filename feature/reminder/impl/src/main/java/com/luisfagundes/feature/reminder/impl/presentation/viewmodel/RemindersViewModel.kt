package com.luisfagundes.feature.reminder.impl.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.luisfagundes.core.common.presentation.arch.viewmodel.ViewModel
import com.luisfagundes.core.common.tools.ResourceProvider
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import com.luisfagundes.feature.reminder.api.model.toReminder
import com.luisfagundes.feature.reminder.api.schedule.ReminderScheduler
import com.luisfagundes.feature.reminder.impl.R
import com.luisfagundes.feature.reminder.impl.domain.usecase.DeleteAllRemindersUseCase
import com.luisfagundes.feature.reminder.impl.domain.usecase.StopWordReminderUseCase
import com.luisfagundes.feature.reminder.impl.presentation.effect.RemindersEffect
import com.luisfagundes.feature.reminder.impl.presentation.event.RemindersEvent
import com.luisfagundes.feature.reminder.impl.presentation.state.RemindersState
import com.luisfagundes.feature.reminder.impl.presentation.state.WordReminderUi
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@HiltViewModel
internal class RemindersViewModel @Inject constructor(
    private val repository: SavedWordRepository,
    private val scheduler: ReminderScheduler,
    private val stopWordReminder: StopWordReminderUseCase,
    private val deleteAllReminders: DeleteAllRemindersUseCase,
    private val clock: Clock,
    private val resourceProvider: ResourceProvider
) : ViewModel<RemindersState, RemindersEvent, RemindersEffect>(
    initialState = RemindersState.Loading
) {
    private var observeJob: Job? = null

    override fun dispatchEvent(event: RemindersEvent) {
        when (event) {
            is RemindersEvent.OnLoad -> observeReminders()
            is RemindersEvent.OnReminderClick -> sendEffect {
                RemindersEffect.NavigateToReminderSettings(
                    word = event.reminder.word,
                    partOfSpeech = event.reminder.partOfSpeech,
                    description = event.reminder.definition
                )
            }
            is RemindersEvent.OnDeleteReminder -> deleteReminder(event.word)
            is RemindersEvent.OnDeleteAllReminders -> deleteAll()
        }
    }

    // The screen re-sends OnLoad whenever it is shown again; keep a single live collection.
    // A collection that failed has completed, so OnLoad doubles as the retry.
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeReminders() {
        if (observeJob?.isActive == true) return
        setState { RemindersState.Loading }
        observeJob = viewModelScope.launch {
            repository.observeSavedWords()
                .flatMapLatest { words -> words.toReminders() }
                .catch {
                    val message = resourceProvider.getString(R.string.something_went_wrong)
                    setState { RemindersState.Error(message) }
                }
                .collect { reminders -> setState { RemindersState.Content(reminders) } }
        }
    }

    private fun List<SavedWord>.toReminders(): Flow<List<WordReminderUi>> {
        val reminders = mapNotNull { it.toReminderFlow() }
        if (reminders.isEmpty()) return flowOf(emptyList())
        return combine(reminders) { items ->
            // Soonest first, with the ones that have no known next run at the end.
            items.sortedWith(compareBy(nullsLast()) { it.nextRun?.toInstant() })
        }
    }

    private fun SavedWord.toReminderFlow(): Flow<WordReminderUi>? {
        val reminder = reminder?.toReminder() ?: return null
        return scheduler.observeNextRun(text).map { nextRun ->
            WordReminderUi(
                word = text,
                partOfSpeech = partOfSpeech,
                definition = definition,
                reminder = reminder,
                nextRun = nextRun?.atZone(clock.zone)
            )
        }
    }

    private fun deleteReminder(word: String) {
        viewModelScope.launch {
            stopWordReminder(word).onFailure {
                val message = resourceProvider.getString(R.string.could_not_delete_reminder, word)
                sendEffect { RemindersEffect.ShowMessage(message) }
            }
        }
    }

    private fun deleteAll() {
        viewModelScope.launch {
            deleteAllReminders().onFailure {
                val message = resourceProvider.getString(R.string.could_not_delete_all_reminders)
                sendEffect { RemindersEffect.ShowMessage(message) }
            }
        }
    }
}
