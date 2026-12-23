package com.luisfagundes.core.dictionary.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface SavedWordDao {

    @Query("SELECT * FROM saved_words ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<SavedWordEntity>>

    @Query("SELECT * FROM saved_words WHERE word = :word")
    fun observe(word: String): Flow<SavedWordEntity?>

    @Query("SELECT * FROM saved_words WHERE word = :word")
    suspend fun get(word: String): SavedWordEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(entity: SavedWordEntity)

    @Query(
        "UPDATE saved_words SET reminderIntervalDays = :intervalDays, " +
            "reminderMinuteOfDay = :minuteOfDay WHERE word = :word",
    )
    suspend fun updateReminder(word: String, intervalDays: Long?, minuteOfDay: Int?)

    @Query(
        "UPDATE saved_words SET partOfSpeech = :partOfSpeech, definition = :definition, " +
            "example = :example, entriesJson = COALESCE(:entriesJson, entriesJson) WHERE word = :word",
    )
    suspend fun updateDefinition(
        word: String,
        partOfSpeech: String,
        definition: String,
        example: String?,
        entriesJson: String?,
    )

    @Query("UPDATE saved_words SET reminderIntervalDays = NULL, reminderMinuteOfDay = NULL")
    suspend fun clearAllReminders()

    @Upsert
    suspend fun upsert(entity: SavedWordEntity)

    @Query("DELETE FROM saved_words WHERE word = :word")
    suspend fun delete(word: String)

    @Query("DELETE FROM saved_words")
    suspend fun deleteAll()
}
