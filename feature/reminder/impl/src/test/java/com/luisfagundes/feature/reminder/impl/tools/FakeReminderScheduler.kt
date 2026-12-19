package com.luisfagundes.feature.reminder.impl.tools

import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.feature.reminder.api.schedule.ReminderScheduler
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal class FakeReminderScheduler : ReminderScheduler {
    val scheduled = mutableMapOf<String, Pair<ReminderFrequency, LocalTime>>()
    val cancelled = mutableListOf<String>()
    private val nextRuns = MutableStateFlow<Map<String, Instant>>(emptyMap())
    var nextRun: Instant? = null

    override fun schedule(word: String, frequency: ReminderFrequency, time: LocalTime) {
        scheduled[word] = frequency to time
    }

    override fun cancel(word: String) {
        cancelled += word
        scheduled -= word
    }

    fun setNextRun(word: String, instant: Instant) {
        nextRuns.value += word to instant
    }

    override fun observeNextRun(word: String): Flow<Instant?> = nextRuns.map { it[word] ?: nextRun }

    override suspend fun nextRun(word: String): Instant? = observeNextRun(word).first()
}
