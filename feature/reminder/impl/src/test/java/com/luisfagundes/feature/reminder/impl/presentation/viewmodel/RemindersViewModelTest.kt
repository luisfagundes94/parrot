package com.luisfagundes.feature.reminder.impl.presentation.viewmodel

import com.luisfagundes.core.dictionary.domain.model.fakeWord
import app.cash.turbine.test
import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.core.dictionary.domain.model.Word
import com.luisfagundes.feature.reminder.impl.R
import com.luisfagundes.feature.reminder.impl.domain.usecase.DeleteAllRemindersUseCase
import com.luisfagundes.feature.reminder.impl.domain.usecase.StopWordReminderUseCase
import com.luisfagundes.feature.reminder.impl.presentation.effect.RemindersEffect
import com.luisfagundes.feature.reminder.impl.presentation.event.RemindersEvent
import com.luisfagundes.feature.reminder.impl.presentation.state.RemindersState
import com.luisfagundes.feature.reminder.impl.tools.FakeReminderScheduler
import com.luisfagundes.feature.reminder.impl.tools.FakeResourceProvider
import com.luisfagundes.feature.reminder.impl.tools.FakeSavedWordRepository
import com.luisfagundes.feature.reminder.impl.tools.MainDispatcherExtension
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

internal class RemindersViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    private val repository = FakeSavedWordRepository()
    private val scheduler = FakeReminderScheduler()
    private val resourceProvider = FakeResourceProvider()
    private val clock = Clock.fixed(Instant.parse("2026-11-07T10:00:00Z"), ZoneOffset.UTC)
    private val viewModel = RemindersViewModel(
        repository,
        scheduler,
        StopWordReminderUseCase(repository, scheduler),
        DeleteAllRemindersUseCase(repository, scheduler),
        clock,
        resourceProvider
    )

    private val later = fakeWord.copy(reminder = Reminder(ReminderFrequency.WEEKLY, LocalTime.of(9, 0)))
    private val sooner = fakeWord.copy(text = "resilient", reminder = Reminder(ReminderFrequency.DAILY, LocalTime.of(10, 0)))
    private val bookmarked = fakeWord.copy(text = "ephemeral")

    @Test
    fun `starts in loading state`() {
        assertEquals(RemindersState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `OnLoad lists only reminded words, soonest first`() {
        // Given
        repository.words.value = listOf(later, bookmarked, sooner)
        scheduler.setNextRun("serendipity", Instant.parse("2026-11-10T09:00:00Z"))
        scheduler.setNextRun("resilient", Instant.parse("2026-11-08T10:00:00Z"))

        // When
        viewModel.dispatchEvent(RemindersEvent.OnLoad)

        // Then
        assertEquals(listOf("resilient", "serendipity"), content().reminders.map { it.word })
    }

    @Test
    fun `next run updates once the work is scheduled`() {
        // Given a reminder whose work is not enqueued yet
        repository.words.value = listOf(sooner)
        viewModel.dispatchEvent(RemindersEvent.OnLoad)
        assertNull(content().reminders.single().nextRun)

        // When
        scheduler.setNextRun("resilient", Instant.parse("2026-11-08T10:00:00Z"))

        // Then
        assertEquals(
            Instant.parse("2026-11-08T10:00:00Z"),
            content().reminders.single().nextRun?.toInstant()
        )
    }

    @Test
    fun `OnLoad without reminders shows empty content`() {
        // Given
        repository.words.value = listOf(bookmarked)

        // When
        viewModel.dispatchEvent(RemindersEvent.OnLoad)

        // Then
        assertTrue(content().reminders.isEmpty())
    }

    @Test
    fun `OnLoad shows an error and can retry`() {
        // Given
        repository.observeFailure = IllegalStateException("corrupt")
        viewModel.dispatchEvent(RemindersEvent.OnLoad)
        assertInstanceOf(RemindersState.Error::class.java, viewModel.uiState.value)

        // When
        repository.observeFailure = null
        repository.words.value = listOf(sooner)
        viewModel.dispatchEvent(RemindersEvent.OnLoad)

        // Then
        assertEquals(1, content().reminders.size)
    }

    @Test
    fun `OnDeleteReminder removes only that reminder`() {
        // Given
        repository.words.value = listOf(later, sooner)
        viewModel.dispatchEvent(RemindersEvent.OnLoad)

        // When
        viewModel.dispatchEvent(RemindersEvent.OnDeleteReminder("resilient"))

        // Then
        assertEquals(listOf("serendipity"), content().reminders.map { it.word })
        assertEquals(listOf("resilient"), scheduler.cancelled)
    }

    @Test
    fun `OnDeleteAllReminders empties the list`() {
        // Given
        repository.words.value = listOf(later, sooner)
        viewModel.dispatchEvent(RemindersEvent.OnLoad)

        // When
        viewModel.dispatchEvent(RemindersEvent.OnDeleteAllReminders)

        // Then
        assertTrue(content().reminders.isEmpty())
        assertEquals(2, repository.words.value.size)
    }

    @Test
    fun `failed delete shows a message`() = runTest {
        // Given
        repository.failure = IllegalStateException("disk full")

        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(RemindersEvent.OnDeleteReminder("resilient"))

            // Then
            val message = resourceProvider.getString(R.string.could_not_delete_reminder, "resilient")
            assertEquals(RemindersEffect.ShowMessage(message), awaitItem())
        }
    }

    @Test
    fun `failed delete all shows a message`() = runTest {
        // Given
        repository.failure = IllegalStateException("disk full")

        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(RemindersEvent.OnDeleteAllReminders)

            // Then
            val message = resourceProvider.getString(R.string.could_not_delete_all_reminders)
            assertEquals(RemindersEffect.ShowMessage(message), awaitItem())
        }
    }

    @Test
    fun `OnReminderClick navigates to the reminder settings`() = runTest {
        // Given
        repository.words.value = listOf(sooner)
        viewModel.dispatchEvent(RemindersEvent.OnLoad)

        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(RemindersEvent.OnReminderClick(content().reminders.single()))

            // Then
            assertEquals(
                RemindersEffect.NavigateToReminderSettings("resilient"),
                awaitItem()
            )
        }
    }

    private fun content() = viewModel.uiState.value as RemindersState.Content
}
