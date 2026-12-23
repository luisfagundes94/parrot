package com.luisfagundes.feature.reminder.impl.domain.usecase

import com.luisfagundes.core.dictionary.domain.model.fakeWord
import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.core.dictionary.domain.model.Word
import com.luisfagundes.feature.reminder.impl.tools.FakeReminderScheduler
import com.luisfagundes.feature.reminder.impl.tools.FakeSavedWordRepository
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class DeleteAllRemindersUseCaseTest {

    private val repository = FakeSavedWordRepository()
    private val scheduler = FakeReminderScheduler()
    private val deleteAllReminders = DeleteAllRemindersUseCase(repository, scheduler)
    private val reminded = fakeWord.copy(reminder = Reminder(ReminderFrequency.DAILY, LocalTime.of(9, 0)))
    private val bookmarked = fakeWord.copy(text = "resilient")

    @Test
    fun `clears reminders, keeps the words and cancels their work`() = runTest {
        // Given
        repository.words.value = listOf(reminded, bookmarked)

        // When
        val result = deleteAllReminders()

        // Then
        assertTrue(result.isSuccess)
        assertEquals(listOf(reminded.copy(reminder = null), bookmarked), repository.words.value)
        assertEquals(listOf("serendipity"), scheduler.cancelled)
    }

    @Test
    fun `cancels nothing when clearing fails`() = runTest {
        // Given
        repository.words.value = listOf(reminded)
        repository.failure = IllegalStateException("disk full")

        // When
        val result = deleteAllReminders()

        // Then
        assertTrue(result.isFailure)
        assertTrue(scheduler.cancelled.isEmpty())
    }
}
