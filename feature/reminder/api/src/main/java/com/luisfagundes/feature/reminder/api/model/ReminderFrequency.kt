package com.luisfagundes.feature.reminder.api.model

enum class ReminderFrequency(val days: Long) {
    DAILY(1),
    WEEKLY(7),
    MONTHLY(30)
}