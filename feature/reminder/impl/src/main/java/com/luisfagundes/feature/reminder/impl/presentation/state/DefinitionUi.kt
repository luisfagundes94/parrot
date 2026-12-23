package com.luisfagundes.feature.reminder.impl.presentation.state

internal data class DefinitionUi(
    val partOfSpeech: String,
    val text: String,
    val example: String? = null
) {
    fun isSameAs(other: DefinitionUi) =
        partOfSpeech == other.partOfSpeech && text == other.text
}
