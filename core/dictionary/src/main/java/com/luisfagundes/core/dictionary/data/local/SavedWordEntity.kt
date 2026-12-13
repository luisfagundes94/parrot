package com.luisfagundes.core.dictionary.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.luisfagundes.core.dictionary.domain.model.SavedWord

/** A word the user bookmarked, keyed by the normalized (trimmed, lowercase) word. */
@Entity(tableName = "saved_words")
internal data class SavedWordEntity(
    @PrimaryKey val word: String,
    val partOfSpeech: String,
    val definition: String,
    val savedAtMillis: Long,
)

internal fun SavedWordEntity.toDomain() = SavedWord(
    word = word,
    partOfSpeech = partOfSpeech,
    definition = definition,
)
