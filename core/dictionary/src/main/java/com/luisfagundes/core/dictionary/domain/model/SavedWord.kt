package com.luisfagundes.core.dictionary.domain.model

data class SavedWord(
    val text: String,
    val partOfSpeech: String,
    val definition: String,
    val reminder: WordReminder? = null,
)

data class WordReminder(
    val intervalDays: Long,
    val minuteOfDay: Int,
)
