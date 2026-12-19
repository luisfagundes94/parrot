package com.luisfagundes.feature.reminder.api.presentation

import android.content.Context
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.feature.reminder.api.R

fun ReminderFrequency.toLabel(context: Context): String {
    return when (this) {
        ReminderFrequency.DAILY -> context.getString(R.string.daily)
        ReminderFrequency.WEEKLY -> context.getString(R.string.weekly)
        ReminderFrequency.MONTHLY -> context.getString(R.string.monthly)
    }
}
