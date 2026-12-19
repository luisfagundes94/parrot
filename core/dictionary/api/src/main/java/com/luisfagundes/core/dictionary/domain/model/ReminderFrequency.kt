package com.luisfagundes.core.dictionary.domain.model

enum class ReminderFrequency(val days: Long) {
    DAILY(1),
    WEEKLY(7),
    MONTHLY(30)
}