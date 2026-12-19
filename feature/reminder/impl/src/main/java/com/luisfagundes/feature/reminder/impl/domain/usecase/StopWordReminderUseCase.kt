package com.luisfagundes.feature.reminder.impl.domain.usecase

import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import com.luisfagundes.feature.reminder.api.schedule.ReminderScheduler
import javax.inject.Inject

internal class StopWordReminderUseCase @Inject constructor(
    private val repository: SavedWordRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke(word: String): Result<Unit> =
        repository.clearReminder(word).onSuccess { scheduler.cancel(word) }
}
