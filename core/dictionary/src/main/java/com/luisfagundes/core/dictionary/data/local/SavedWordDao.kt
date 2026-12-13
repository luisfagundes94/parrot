package com.luisfagundes.core.dictionary.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface SavedWordDao {

    @Query("SELECT * FROM saved_words ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<SavedWordEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_words WHERE word = :word)")
    fun observeIsSaved(word: String): Flow<Boolean>

    @Upsert
    suspend fun upsert(entity: SavedWordEntity)

    @Query("DELETE FROM saved_words WHERE word = :word")
    suspend fun delete(word: String)

    @Query("DELETE FROM saved_words")
    suspend fun deleteAll()
}
