package com.luisfagundes.feature.word.impl.presentation.viewmodel

import app.cash.turbine.test
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.model.WordReminder
import com.luisfagundes.feature.word.api.navigation.WordReminderSettingsKey
import com.luisfagundes.feature.word.impl.domain.model.Reminder
import com.luisfagundes.feature.word.impl.domain.model.ReminderFrequency
import com.luisfagundes.feature.word.impl.domain.usecase.SetWordReminderUseCase
import com.luisfagundes.feature.word.impl.domain.usecase.StopWordReminderUseCase
import com.luisfagundes.feature.word.impl.presentation.effect.WordReminderSettingsEffect
import com.luisfagundes.feature.word.impl.presentation.event.WordReminderSettingsEvent
import com.luisfagundes.feature.word.impl.presentation.state.WordReminderSettingsState
import com.luisfagundes.feature.word.impl.tools.FakeReminderScheduler
import com.luisfagundes.feature.word.impl.tools.FakeResourceProvider
import com.luisfagundes.feature.word.impl.tools.FakeSavedWordRepository
import com.luisfagundes.feature.word.impl.tools.MainDispatcherExtension
import java.time.Clock
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

internal class WordReminderSettingsViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    private val scheduler = FakeReminderScheduler()
    private val repository = FakeSavedWordRepository()
    // Saturday, 10:00
    private val clock = Clock.fixed(Instant.parse("2026-11-07T10:00:00Z"), ZoneOffset.UTC)
    private val viewModel by lazy {
        WordReminderSettingsViewModel(
            WordReminderSettingsKey("serendipity", "noun", "First definition."),
            repository,
            SetWordReminderUseCase(repository, scheduler),
            StopWordReminderUseCase(repository, scheduler),
            scheduler,
            clock,
            FakeResourceProvider()
        )
    }

    @Test
    fun `OnBackClick navigates back`() = runTest {
        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(WordReminderSettingsEvent.OnBackClick)

            // Then
            assertEquals(WordReminderSettingsEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `starts with the existing reminder of the word selected`() {
        // Given
        givenSavedReminder()

        // Then
        val content = content()
        assertEquals(ReminderFrequency.WEEKLY, content.selectedFrequency)
        assertEquals(LocalTime.of(18, 30), content.selectedTime)
        assertTrue(content.hasReminder)
    }

    @Test
    fun `starts empty for a word without a reminder`() {
        val content = content()

        assertNull(content.selectedFrequency)
        assertFalse(content.hasReminder)
    }

    @Test
    fun `OnSaveReminderClick saves the word and schedules its reminder`() = runTest {
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnFrequencySelected(ReminderFrequency.WEEKLY))
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnTimeSelected(LocalTime.of(18, 30)))

        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(WordReminderSettingsEvent.OnSaveReminderClick)

            // Then
            val reminder = Reminder(ReminderFrequency.WEEKLY, LocalTime.of(18, 30))
            assertEquals(WordReminderSettingsEffect.ReminderSaved(reminder), awaitItem())
            assertEquals(
                mapOf("serendipity" to (ReminderFrequency.WEEKLY to LocalTime.of(18, 30))),
                scheduler.scheduled
            )
            assertEquals(
                listOf(
                    SavedWord("serendipity", "noun", "First definition.", WordReminder(7, 1110))
                ),
                repository.words.value
            )
        }
    }

    @Test
    fun `OnSaveReminderClick without frequency does not schedule`() {
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnSaveReminderClick)

        assertTrue(scheduler.scheduled.isEmpty())
    }

    @Test
    fun `failed save shows an error and retry restores the selection`() {
        // Given
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnFrequencySelected(ReminderFrequency.DAILY))
        repository.failure = IllegalStateException("disk full")

        // When
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnSaveReminderClick)

        // Then
        assertInstanceOf(WordReminderSettingsState.Error::class.java, viewModel.uiState.value)
        assertTrue(scheduler.scheduled.isEmpty())

        // When
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnRetrySavingReminder)

        // Then
        assertEquals(ReminderFrequency.DAILY, content().selectedFrequency)
    }

    @Test
    fun `failed load shows an error and retry loads again`() {
        repository.failure = IllegalStateException("disk full")
        assertInstanceOf(WordReminderSettingsState.Error::class.java, viewModel.uiState.value)

        repository.failure = null
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnRetrySavingReminder)

        assertFalse(content().hasReminder)
    }

    @Test
    fun `OnTurnOffReminderClick cancels the reminder and keeps the word`() = runTest {
        givenSavedReminder()

        viewModel.uiEffect.test {
            viewModel.dispatchEvent(WordReminderSettingsEvent.OnTurnOffReminderClick)

            assertEquals(WordReminderSettingsEffect.ReminderTurnedOff, awaitItem())
            assertEquals(listOf("serendipity"), scheduler.cancelled)
            assertNull(repository.words.value.single().reminder)
        }
    }

    @Test
    fun `next reminder follows the selected frequency and time`() {
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnFrequencySelected(ReminderFrequency.DAILY))
        assertEquals(at("2026-11-08T09:00:00Z"), content().nextReminder)

        viewModel.dispatchEvent(WordReminderSettingsEvent.OnTimeSelected(LocalTime.of(18, 30)))
        assertEquals(at("2026-11-07T18:30:00Z"), content().nextReminder)

        viewModel.dispatchEvent(WordReminderSettingsEvent.OnFrequencySelected(ReminderFrequency.WEEKLY))
        assertEquals(at("2026-11-13T18:30:00Z"), content().nextReminder)
    }

    @Test
    fun `next reminder of an active reminder is the scheduled run`() {
        scheduler.nextRun = Instant.parse("2026-11-10T18:30:00Z")
        givenSavedReminder()

        assertEquals(at("2026-11-10T18:30:00Z"), content().nextReminder)

        viewModel.dispatchEvent(WordReminderSettingsEvent.OnTimeSelected(LocalTime.of(20, 0)))
        assertEquals(at("2026-11-13T20:00:00Z"), content().nextReminder)
    }

    @Test
    fun `saving an unchanged active reminder does not reschedule it`() = runTest {
        scheduler.nextRun = Instant.parse("2026-11-10T18:30:00Z")
        givenSavedReminder()

        viewModel.uiEffect.test {
            viewModel.dispatchEvent(WordReminderSettingsEvent.OnSaveReminderClick)

            val reminder = Reminder(ReminderFrequency.WEEKLY, LocalTime.of(18, 30))
            assertEquals(WordReminderSettingsEffect.ReminderSaved(reminder), awaitItem())
            assertTrue(scheduler.scheduled.isEmpty())
        }
    }

    private fun at(instant: String) = Instant.parse(instant).atZone(ZoneOffset.UTC)

    private fun givenSavedReminder() {
        repository.words.value = listOf(
            SavedWord("serendipity", "noun", "First definition.", WordReminder(7, 1110))
        )
    }

    private fun content() = viewModel.uiState.value as WordReminderSettingsState.Content
}
