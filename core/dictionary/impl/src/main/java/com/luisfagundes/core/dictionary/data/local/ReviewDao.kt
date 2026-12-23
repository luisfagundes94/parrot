package com.luisfagundes.core.dictionary.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ReviewDao {

    @Transaction
    @Query("SELECT * FROM saved_words ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<SavedWordWithReview>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_words WHERE word = :word)")
    suspend fun isSaved(word: String): Boolean

    @Upsert
    suspend fun upsert(entity: WordReviewEntity)

    @Transaction
    suspend fun upsertIfSaved(entity: WordReviewEntity) {
        if (isSaved(entity.word)) upsert(entity)
    }
}
