package com.luisfagundes.feature.word.impl.domain.model

internal enum class ReminderFrequency(val days: Long) {
    DAILY(1),
    WEEKLY(7),
    MONTHLY(30)
}