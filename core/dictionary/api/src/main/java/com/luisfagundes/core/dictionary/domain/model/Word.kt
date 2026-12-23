package com.luisfagundes.core.dictionary.domain.model

data class Word(
    val text: String,
    val phonetic: String? = null,
    val audioUrl: String? = null,
    val meanings: List<Meaning> = emptyList(),
    val chosen: ChosenDefinition? = null,
    val reminder: Reminder? = null,
) {
    val chosenOrFirst: ChosenDefinition?
        get() = chosen ?: meanings.firstNotNullOfOrNull { meaning ->
            meaning.definitions.firstOrNull { it.text.isNotBlank() }
                ?.let { ChosenDefinition(meaning.partOfSpeech, it) }
        }

    val partOfSpeech: String get() = chosenOrFirst?.partOfSpeech.orEmpty()
    val definition: String get() = chosenOrFirst?.definition?.text.orEmpty()
    val example: String? get() = chosenOrFirst?.definition?.example
}

data class ChosenDefinition(
    val partOfSpeech: String,
    val definition: Definition,
)

data class Meaning(
    val partOfSpeech: String,
    val definitions: List<Definition>,
    val synonyms: List<String>,
    val antonyms: List<String>,
)

data class Definition(
    val text: String,
    val example: String?,
)
