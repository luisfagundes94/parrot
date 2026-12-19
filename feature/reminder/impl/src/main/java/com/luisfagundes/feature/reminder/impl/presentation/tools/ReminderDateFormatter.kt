package com.luisfagundes.feature.reminder.impl.presentation.tools

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val DATE_SKELETON = "EEEMMMd"

@Composable
internal fun LocalDate.toDisplayText(): String {
    val locale = LocalConfiguration.current.locales[0]
    val pattern = DateFormat.getBestDateTimePattern(locale, DATE_SKELETON)
    return format(DateTimeFormatter.ofPattern(pattern, locale))
}
