package com.luisfagundes.core.dictionary.domain.repository

import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.model.WordReminder
import kotlinx.coroutines.flow.Flow

interface SavedWordRepository {
    /** Emits the saved words, most recently saved first, every time the collection changes. */
    fun observeSavedWords(): Flow<List<SavedWord>>
    fun observeSavedWord(word: String): Flow<SavedWord?>
    suspend fun getSavedWord(word: String): Result<SavedWord?>
    suspend fun save(word: SavedWord): Result<Unit>
    suspend fun remove(word: String): Result<Unit>
    suspend fun removeAll(): Result<Unit>

    suspend fun setReminder(word: SavedWord, reminder: WordReminder): Result<Unit>
    suspend fun clearReminder(word: String): Result<Unit>
    suspend fun clearAllReminders(): Result<Unit>
}
