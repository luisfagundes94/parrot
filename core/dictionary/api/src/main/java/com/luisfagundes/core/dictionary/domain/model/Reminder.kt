package com.luisfagundes.core.dictionary.domain.model

import java.time.LocalTime
import java.time.ZonedDateTime

data class Reminder(
    val frequency: ReminderFrequency,
    val time: LocalTime
)

fun Reminder.firstOccurrence(now: ZonedDateTime): ZonedDateTime {
    var nextTime = now.with(time)
    if (!nextTime.isAfter(now)) nextTime = nextTime.plusDays(1)
    return nextTime.plusDays(frequency.days - 1)
}
