package com.luisfagundes.feature.word.impl.domain.model

import com.luisfagundes.core.dictionary.domain.model.WordReminder
import java.time.LocalTime
import java.time.ZonedDateTime

internal data class Reminder(
    val frequency: ReminderFrequency,
    val time: LocalTime
)

/** When a reminder set at [now] fires for the first time. */
internal fun Reminder.firstOccurrence(now: ZonedDateTime): ZonedDateTime {
    var nextTime = now.with(time)
    if (!nextTime.isAfter(now)) nextTime = nextTime.plusDays(1)
    return nextTime.plusDays(frequency.days - 1)
}

internal fun Reminder.toWordReminder() = WordReminder(
    intervalDays = frequency.days,
    minuteOfDay = time.hour * MINUTES_PER_HOUR + time.minute
)

internal fun WordReminder.toReminder(): Reminder? {
    val frequency = ReminderFrequency.entries.find { it.days == intervalDays } ?: return null
    return Reminder(
        frequency = frequency,
        time = LocalTime.of(minuteOfDay / MINUTES_PER_HOUR, minuteOfDay % MINUTES_PER_HOUR)
    )
}

private const val MINUTES_PER_HOUR = 60
