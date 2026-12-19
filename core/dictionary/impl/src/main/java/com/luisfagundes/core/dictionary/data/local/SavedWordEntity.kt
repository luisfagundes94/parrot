package com.luisfagundes.core.dictionary.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.model.WordReminder

/** A word the user bookmarked, keyed by the normalized (trimmed, lowercase) word. */
@Entity(tableName = "saved_words")
internal data class SavedWordEntity(
    @PrimaryKey val word: String,
    val partOfSpeech: String,
    val definition: String,
    val savedAtMillis: Long,
    val reminderIntervalDays: Long? = null,
    val reminderMinuteOfDay: Int? = null,
)

internal fun SavedWordEntity.toDomain() = SavedWord(
    text = word,
    partOfSpeech = partOfSpeech,
    definition = definition,
    reminder = toReminder(),
)

private fun SavedWordEntity.toReminder(): WordReminder? {
    return WordReminder(
        intervalDays = reminderIntervalDays ?: return null,
        minuteOfDay = reminderMinuteOfDay ?: return null,
    )
}
