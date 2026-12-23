package com.luisfagundes.core.dictionary.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.luisfagundes.core.common.tools.safeRunCatching
import com.luisfagundes.core.dictionary.data.model.toDomain
import com.luisfagundes.core.dictionary.data.model.toResponse
import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.core.dictionary.domain.model.ChosenDefinition
import com.luisfagundes.core.dictionary.domain.model.Definition
import com.luisfagundes.core.dictionary.domain.model.Word
import java.time.LocalTime
import kotlinx.serialization.json.Json

/** A word the user bookmarked, keyed by the normalized (trimmed, lowercase) word. */
@Entity(tableName = "saved_words")
internal data class SavedWordEntity(
    @PrimaryKey val word: String,
    val partOfSpeech: String,
    val definition: String,
    val savedAtMillis: Long,
    val reminderIntervalDays: Long? = null,
    val reminderMinuteOfDay: Int? = null,
    val example: String? = null,
    val entriesJson: String? = null,
)

internal fun SavedWordEntity.toDomain() = Word(
    text = word,
    chosen = toChosenDefinition(),
    reminder = toReminder(),
)

private fun SavedWordEntity.toChosenDefinition(): ChosenDefinition? {
    if (partOfSpeech.isBlank() && definition.isBlank()) return null
    return ChosenDefinition(partOfSpeech, Definition(definition, example))
}

private fun SavedWordEntity.decodeDetailsOrNull(json: Json): Word? {
    val stored = entriesJson ?: return null
    return safeRunCatching {
        json.decodeFromString(entriesSerializer, stored).toDomain()
    }.getOrNull()
}

internal fun Word.toEntriesJson(json: Json): String? =
    if (meanings.isEmpty()) null else json.encodeToString(entriesSerializer, listOf(toResponse()))

internal fun SavedWordEntity.toDomain(json: Json): Word {
    val word = toDomain()
    val details = decodeDetailsOrNull(json) ?: return word
    return word.copy(
        phonetic = details.phonetic,
        audioUrl = details.audioUrl,
        meanings = details.meanings,
    )
}

private const val MINUTES_PER_HOUR = 60

internal fun LocalTime.toMinuteOfDay() = hour * MINUTES_PER_HOUR + minute

// A stored interval that no longer matches a frequency reads as no reminder.
private fun SavedWordEntity.toReminder(): Reminder? {
    val frequency = ReminderFrequency.entries.find { it.days == reminderIntervalDays } ?: return null
    val minuteOfDay = reminderMinuteOfDay ?: return null
    return Reminder(
        frequency = frequency,
        time = LocalTime.of(minuteOfDay / MINUTES_PER_HOUR, minuteOfDay % MINUTES_PER_HOUR),
    )
}
