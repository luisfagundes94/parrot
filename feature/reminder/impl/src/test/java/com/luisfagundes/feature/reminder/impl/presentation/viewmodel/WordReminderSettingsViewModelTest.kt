package com.luisfagundes.feature.reminder.impl.presentation.viewmodel

import com.luisfagundes.core.dictionary.domain.model.fakeWord
import app.cash.turbine.test
import com.luisfagundes.core.dictionary.domain.model.ChosenDefinition
import com.luisfagundes.core.dictionary.domain.model.Definition
import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.core.dictionary.domain.model.Word
import com.luisfagundes.feature.reminder.api.navigation.ReminderSettingsNavKey
import com.luisfagundes.feature.reminder.impl.domain.usecase.SetWordReminderUseCase
import com.luisfagundes.feature.reminder.impl.domain.usecase.StopWordReminderUseCase
import com.luisfagundes.feature.reminder.impl.presentation.effect.WordReminderSettingsEffect
import com.luisfagundes.feature.reminder.impl.presentation.event.WordReminderSettingsEvent
import com.luisfagundes.feature.reminder.impl.presentation.state.WordReminderSettingsState
import com.luisfagundes.feature.reminder.impl.tools.FakeDictionaryRepository
import com.luisfagundes.feature.reminder.impl.tools.FakeReminderScheduler
import com.luisfagundes.feature.reminder.impl.tools.FakeResourceProvider
import com.luisfagundes.feature.reminder.impl.tools.FakeSavedWordRepository
import com.luisfagundes.feature.reminder.impl.tools.MainDispatcherExtension
import java.time.Clock
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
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
    private val dictionary = FakeDictionaryRepository()
    private val first = ChosenDefinition("noun", Definition("First definition.", "An example."))
    private val second = ChosenDefinition("verb", Definition("Second definition.", null))
    // Saturday, 10:00
    private val clock = Clock.fixed(Instant.parse("2026-11-07T10:00:00Z"), ZoneOffset.UTC)
    private val viewModel by lazy {
        WordReminderSettingsViewModel(
            ReminderSettingsNavKey("serendipity"),
            repository,
            dictionary,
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

        // When
        val content = content()

        // Then
        assertEquals(ReminderFrequency.WEEKLY, content.selectedFrequency)
        assertEquals(LocalTime.of(18, 30), content.selectedTime)
        assertTrue(content.word.reminder != null)
    }

    @Test
    fun `starts with daily selected for a word without a reminder`() {
        // When
        val content = content()

        // Then
        assertEquals(ReminderFrequency.DAILY, content.selectedFrequency)
        assertEquals(LocalTime.of(9, 0), content.selectedTime)
        assertFalse(content.word.reminder != null)
    }

    @Test
    fun `OnSaveReminderClick saves the word and schedules its reminder`() = runTest {
        // Given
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
                    fakeWord.copy(chosen = first, reminder = Reminder(ReminderFrequency.WEEKLY, LocalTime.of(18, 30)), meanings = meanings())
                ),
                repository.words.value.map { it.copy(chosen = it.chosenOrFirst) }
            )
        }
    }

    @Test
    fun `OnSaveReminderClick without changes schedules a daily reminder`() {
        // When
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnSaveReminderClick)

        // Then
        assertEquals(
            mapOf("serendipity" to (ReminderFrequency.DAILY to LocalTime.of(9, 0))),
            scheduler.scheduled
        )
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
        // Given
        repository.failure = IllegalStateException("disk full")

        // Then
        assertInstanceOf(WordReminderSettingsState.Error::class.java, viewModel.uiState.value)

        // When
        repository.failure = null
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnRetrySavingReminder)

        // Then
        assertFalse((content().word.reminder != null))
    }

    @Test
    fun `OnTurnOffReminderClick cancels the reminder and keeps the word`() = runTest {
        // Given
        givenSavedReminder()

        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(WordReminderSettingsEvent.OnTurnOffReminderClick)

            // Then
            assertEquals(WordReminderSettingsEffect.ReminderTurnedOff, awaitItem())
            assertEquals(listOf("serendipity"), scheduler.cancelled)
            assertNull(repository.words.value.single().reminder)
        }
    }

    @Test
    fun `next reminder follows the selected frequency and time`() {
        // When
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnFrequencySelected(ReminderFrequency.DAILY))

        // Then
        assertEquals(at("2026-11-08T09:00:00Z"), content().nextReminder)

        // When
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnTimeSelected(LocalTime.of(18, 30)))

        // Then
        assertEquals(at("2026-11-07T18:30:00Z"), content().nextReminder)

        // When
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnFrequencySelected(ReminderFrequency.WEEKLY))

        // Then
        assertEquals(at("2026-11-13T18:30:00Z"), content().nextReminder)
    }

    @Test
    fun `next reminder of an active reminder is the scheduled run`() {
        // Given
        scheduler.nextRun = Instant.parse("2026-11-10T18:30:00Z")
        givenSavedReminder()

        // Then
        assertEquals(at("2026-11-10T18:30:00Z"), content().nextReminder)

        // When
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnTimeSelected(LocalTime.of(20, 0)))

        // Then
        assertEquals(at("2026-11-13T20:00:00Z"), content().nextReminder)
    }

    @Test
    fun `saving an unchanged active reminder does not reschedule it`() = runTest {
        // Given
        scheduler.nextRun = Instant.parse("2026-11-10T18:30:00Z")
        givenSavedReminder()

        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(WordReminderSettingsEvent.OnSaveReminderClick)

            // Then
            val reminder = Reminder(ReminderFrequency.WEEKLY, LocalTime.of(18, 30))
            assertEquals(WordReminderSettingsEffect.ReminderSaved(reminder), awaitItem())
            assertTrue(scheduler.scheduled.isEmpty())
        }
    }

    @Test
    fun `offers every definition of the word`() {
        // Then
        assertEquals(meanings(), content().word.meanings)
    }

    @Test
    fun `reads the meanings of a saved word without a lookup`() {
        // Given
        repository.words.value = listOf(
            fakeWord.copy(chosen = second, meanings = meanings())
        )
        dictionary.failure = IllegalStateException("offline")

        // Then
        assertEquals(meanings(), content().word.meanings)
    }

    @Test
    fun `saving an unsaved word keeps its meanings`() {
        // When
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnSaveReminderClick)

        // Then
        assertEquals(meanings(), repository.words.value.single().meanings)
    }

    @Test
    fun `a saved word without details keeps its definition when the lookup fails`() {
        // Given
        givenSavedReminder()
        dictionary.failure = IllegalStateException("offline")

        // Then
        assertEquals("First definition.", content().word.definition)
        assertTrue(content().word.meanings.isEmpty())
    }

    @Test
    fun `an unsaved word that cannot be looked up shows an error`() {
        // Given
        dictionary.failure = IllegalStateException("offline")

        // Then
        assertInstanceOf(WordReminderSettingsState.Error::class.java, viewModel.uiState.value)
    }

    @Test
    fun `saved definition takes priority over the navigation key`() {
        // Given
        repository.words.value = listOf(fakeWord.copy(chosen = second))

        // Then
        assertEquals(second, content().word.chosenOrFirst)
    }

    @Test
    fun `OnSaveReminderClick stores the chosen definition`() {
        // Given
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnDefinitionSelected(second))

        // When
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnSaveReminderClick)

        // Then
        val saved = repository.words.value.single()
        assertEquals("verb", saved.partOfSpeech)
        assertEquals("Second definition.", saved.definition)
    }

    @Test
    fun `changing only the definition keeps the scheduled run`() {
        // Given
        scheduler.nextRun = Instant.parse("2026-11-10T18:30:00Z")
        givenSavedReminder()
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnDefinitionSelected(second))

        // When
        viewModel.dispatchEvent(WordReminderSettingsEvent.OnSaveReminderClick)

        // Then
        assertEquals("Second definition.", repository.words.value.single().definition)
        assertTrue(scheduler.scheduled.isEmpty())
    }

    private fun at(instant: String) = Instant.parse(instant).atZone(ZoneOffset.UTC)

    private fun givenSavedReminder() {
        repository.words.value = listOf(
            fakeWord.copy(chosen = first, reminder = Reminder(ReminderFrequency.WEEKLY, LocalTime.of(18, 30)))
        )
    }

    private fun meanings() = runBlocking { FakeDictionaryRepository().search("serendipity").getOrThrow().meanings }

    private fun content() = viewModel.uiState.value as WordReminderSettingsState.Content
}
