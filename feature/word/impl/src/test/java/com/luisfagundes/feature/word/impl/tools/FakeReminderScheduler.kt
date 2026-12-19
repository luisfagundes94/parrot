package com.luisfagundes.feature.word.impl.tools

import com.luisfagundes.feature.word.impl.domain.model.ReminderFrequency
import com.luisfagundes.feature.word.impl.domain.schedule.ReminderScheduler
import java.time.Instant
import java.time.LocalTime

internal class FakeReminderScheduler : ReminderScheduler {
    val scheduled = mutableMapOf<String, Pair<ReminderFrequency, LocalTime>>()
    val cancelled = mutableListOf<String>()
    var nextRun: Instant? = null

    override fun schedule(word: String, frequency: ReminderFrequency, time: LocalTime) {
        scheduled[word] = frequency to time
    }

    override fun cancel(word: String) {
        cancelled += word
        scheduled -= word
    }

    override suspend fun nextRun(word: String): Instant? = nextRun
}
