package com.luisfagundes.core.dictionary.domain.model

data class SavedWord(
    val text: String,
    val partOfSpeech: String,
    val definition: String,
    val reminder: Reminder? = null,
    val example: String? = null,
    val entries: List<WordEntry> = emptyList(),
)
