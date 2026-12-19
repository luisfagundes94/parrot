package com.luisfagundes.feature.reminder.api.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object RemindersNavKey : NavKey

@Serializable
data class ReminderSettingsNavKey(
    val word: String,
    val partOfSpeech: String,
    val description: String
) : NavKey
