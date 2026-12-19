package com.luisfagundes.feature.word.impl.presentation.tools

import android.content.Context
import android.text.format.DateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private const val TIME_PATTERN_24_HOUR = "HH:mm"
private const val TIME_PATTERN_12_HOUR = "h:mm a"

internal fun LocalTime.toDisplayText(context: Context): String {
    val is24Hour = DateFormat.is24HourFormat(context)
    val pattern = if (is24Hour) TIME_PATTERN_24_HOUR else TIME_PATTERN_12_HOUR
    return format(DateTimeFormatter.ofPattern(pattern))
}
