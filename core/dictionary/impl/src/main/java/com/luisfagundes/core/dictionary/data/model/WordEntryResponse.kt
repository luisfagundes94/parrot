package com.luisfagundes.core.dictionary.data.model

import com.luisfagundes.core.dictionary.domain.model.Definition
import com.luisfagundes.core.dictionary.domain.model.Meaning
import com.luisfagundes.core.dictionary.domain.model.Word
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WordEntryResponse(
    @SerialName("word") val word: String,
    @SerialName("phonetic") val phonetic: String? = null,
    @SerialName("phonetics") val phonetics: List<PhoneticResponse> = emptyList(),
    @SerialName("meanings") val meanings: List<MeaningResponse> = emptyList(),
)

@Serializable
internal data class PhoneticResponse(
    @SerialName("text") val text: String? = null,
    @SerialName("audio") val audio: String? = null,
)

@Serializable
internal data class MeaningResponse(
    @SerialName("partOfSpeech") val partOfSpeech: String = "",
    @SerialName("definitions") val definitions: List<DefinitionResponse> = emptyList(),
    @SerialName("synonyms") val synonyms: List<String> = emptyList(),
    @SerialName("antonyms") val antonyms: List<String> = emptyList(),
)

@Serializable
internal data class DefinitionResponse(
    @SerialName("definition") val definition: String,
    @SerialName("example") val example: String? = null,
)

internal fun List<WordEntryResponse>.toDomain() = Word(
    text = first().word,
    phonetic = firstNotNullOfOrNull { it.phoneticText() },
    audioUrl = firstNotNullOfOrNull { it.audio() },
    meanings = flatMap { entry -> entry.meanings.map { it.toDomain() } },
)

private fun WordEntryResponse.phoneticText() = phonetic?.takeIf { it.isNotBlank() }
    ?: phonetics.firstNotNullOfOrNull { it.text?.takeIf(String::isNotBlank) }

private fun WordEntryResponse.audio() =
    phonetics.firstNotNullOfOrNull { it.audio?.takeIf(String::isNotBlank) }?.toHttpsUrl()

private fun MeaningResponse.toDomain() = Meaning(
    partOfSpeech = partOfSpeech,
    definitions = definitions.map {
        Definition(text = it.definition, example = it.example?.takeIf(String::isNotBlank))
    },
    synonyms = synonyms,
    antonyms = antonyms,
)

/** The API sometimes returns protocol-relative audio URLs (`//host/a.mp3`), which MediaPlayer can't open. */
private fun String.toHttpsUrl() = if (startsWith("//")) "https:$this" else this

internal fun Word.toResponse() = WordEntryResponse(
    word = text,
    phonetic = phonetic,
    phonetics = listOfNotNull(audioUrl?.let { PhoneticResponse(audio = it) }),
    meanings = meanings.map { it.toResponse() },
)

private fun Meaning.toResponse() = MeaningResponse(
    partOfSpeech = partOfSpeech,
    definitions = definitions.map { DefinitionResponse(definition = it.text, example = it.example) },
    synonyms = synonyms,
    antonyms = antonyms,
)
