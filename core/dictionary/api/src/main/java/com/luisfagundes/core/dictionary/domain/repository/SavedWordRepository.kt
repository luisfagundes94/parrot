package com.luisfagundes.core.dictionary.domain.repository

import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.Word
import kotlinx.coroutines.flow.Flow

interface SavedWordRepository {
    /** Emits the saved words, most recently saved first, every time the collection changes. */
    fun observeSavedWords(): Flow<List<Word>>
    fun observeSavedWord(word: String): Flow<Word?>
    suspend fun getSavedWord(word: String): Result<Word?>
    suspend fun save(word: Word): Result<Unit>
    suspend fun remove(word: String): Result<Unit>
    suspend fun removeAll(): Result<Unit>

    suspend fun saveWithReminder(word: Word, reminder: Reminder): Result<Unit>
    suspend fun clearReminder(word: String): Result<Unit>
    suspend fun clearAllReminders(): Result<Unit>
}
