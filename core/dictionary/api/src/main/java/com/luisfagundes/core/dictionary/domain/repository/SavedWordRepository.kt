package com.luisfagundes.core.dictionary.domain.repository

import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import kotlinx.coroutines.flow.Flow

interface SavedWordRepository {
    /** Emits the saved words, most recently saved first, every time the collection changes. */
    fun observeSavedWords(): Flow<List<SavedWord>>
    fun observeSavedWord(word: String): Flow<SavedWord?>
    suspend fun getSavedWord(word: String): Result<SavedWord?>
    suspend fun save(word: SavedWord): Result<Unit>
    suspend fun remove(word: String): Result<Unit>
    suspend fun removeAll(): Result<Unit>

    /** Saves [word] if needed, replacing its definition, and stores [reminder] for it. */
    suspend fun setReminder(word: SavedWord, reminder: Reminder): Result<Unit>
    suspend fun clearReminder(word: String): Result<Unit>
    suspend fun clearAllReminders(): Result<Unit>
}
