package com.luisfagundes.feature.word.impl.presentation.tools

import android.content.Context
import com.luisfagundes.feature.word.impl.R
import com.luisfagundes.feature.word.impl.domain.speech.ReminderFrequency

internal fun ReminderFrequency.toLabel(context: Context): String {
    return when (this) {
        ReminderFrequency.DAILY -> context.getString(R.string.daily)
        ReminderFrequency.WEEKLY -> context.getString(R.string.weekly)
        ReminderFrequency.MONTHLY -> context.getString(R.string.monthly)
    }
}