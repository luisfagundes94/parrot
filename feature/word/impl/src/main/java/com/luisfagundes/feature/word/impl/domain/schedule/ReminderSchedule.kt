package com.luisfagundes.feature.word.impl.domain.schedule

import com.luisfagundes.feature.word.impl.domain.model.ReminderFrequency
import java.time.Instant
import java.time.LocalTime

internal interface ReminderScheduler {
    fun schedule(word: String, frequency: ReminderFrequency, time: LocalTime)
    fun cancel(word: String)

    suspend fun nextRun(word: String): Instant?
}
