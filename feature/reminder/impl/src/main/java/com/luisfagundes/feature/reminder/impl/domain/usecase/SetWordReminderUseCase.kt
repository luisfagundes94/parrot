package com.luisfagundes.feature.reminder.impl.domain.usecase

import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import com.luisfagundes.feature.reminder.api.schedule.ReminderScheduler
import javax.inject.Inject

internal class SetWordReminderUseCase @Inject constructor(
    private val repository: SavedWordRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke(word: SavedWord, reminder: Reminder): Result<Unit> =
        repository.setReminder(word, reminder)
            .onSuccess { scheduler.schedule(word.text, reminder.frequency, reminder.time) }
}
