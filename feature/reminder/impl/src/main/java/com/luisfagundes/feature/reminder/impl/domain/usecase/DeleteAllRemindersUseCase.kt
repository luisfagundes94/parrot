package com.luisfagundes.feature.reminder.impl.domain.usecase

import com.luisfagundes.core.common.tools.safeRunCatching
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import com.luisfagundes.feature.reminder.api.schedule.ReminderScheduler
import javax.inject.Inject
import kotlinx.coroutines.flow.first

internal class DeleteAllRemindersUseCase @Inject constructor(
    private val repository: SavedWordRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke(): Result<Unit> = safeRunCatching {
        val reminded = repository.observeSavedWords().first().filter { it.reminder != null }
        repository.clearAllReminders().getOrThrow()
        reminded.forEach { scheduler.cancel(it.text) }
    }
}
