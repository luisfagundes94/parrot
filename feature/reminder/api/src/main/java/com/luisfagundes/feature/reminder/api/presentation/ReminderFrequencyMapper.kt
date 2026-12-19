package com.luisfagundes.feature.reminder.api.presentation

import android.content.Context
import com.luisfagundes.feature.reminder.api.R
import com.luisfagundes.feature.reminder.api.model.ReminderFrequency

fun ReminderFrequency.toLabel(context: Context): String {
    return when (this) {
        ReminderFrequency.DAILY -> context.getString(R.string.daily)
        ReminderFrequency.WEEKLY -> context.getString(R.string.weekly)
        ReminderFrequency.MONTHLY -> context.getString(R.string.monthly)
    }
}