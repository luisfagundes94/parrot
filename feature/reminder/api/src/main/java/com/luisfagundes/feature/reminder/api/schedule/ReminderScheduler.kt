package com.luisfagundes.feature.reminder.api.schedule

import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow

interface ReminderScheduler {
    fun schedule(word: String, frequency: ReminderFrequency, time: LocalTime)
    fun cancel(word: String)

    fun observeNextRun(word: String): Flow<Instant?>
    suspend fun nextRun(word: String): Instant?
}
