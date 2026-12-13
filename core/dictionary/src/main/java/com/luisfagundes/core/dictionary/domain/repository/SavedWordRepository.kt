package com.luisfagundes.core.dictionary.domain.repository

import com.luisfagundes.core.dictionary.domain.model.SavedWord
import kotlinx.coroutines.flow.Flow

interface SavedWordRepository {
    /** Emits the saved words, most recently saved first, every time the collection changes. */
    fun observeSavedWords(): Flow<List<SavedWord>>
    fun observeIsSaved(word: String): Flow<Boolean>
    suspend fun save(word: SavedWord): Result<Unit>
    suspend fun remove(word: String): Result<Unit>
    suspend fun removeAll(): Result<Unit>
}
