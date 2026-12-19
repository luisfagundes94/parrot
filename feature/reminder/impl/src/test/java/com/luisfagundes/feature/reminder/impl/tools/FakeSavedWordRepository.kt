package com.luisfagundes.feature.reminder.impl.tools

import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.model.WordReminder
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeSavedWordRepository : SavedWordRepository {
    val words = MutableStateFlow<List<SavedWord>>(emptyList())
    var failure: Throwable? = null
    var observeFailure: Throwable? = null

    override fun observeSavedWords(): Flow<List<SavedWord>> =
        observeFailure?.let { error -> kotlinx.coroutines.flow.flow { throw error } } ?: words

    override fun observeSavedWord(word: String): Flow<SavedWord?> =
        words.map { list -> list.find { it.text == word } }

    override suspend fun getSavedWord(word: String): Result<SavedWord?> {
        failure?.let { return Result.failure(it) }
        return Result.success(words.value.find { it.text == word })
    }

    override suspend fun save(word: SavedWord): Result<Unit> {
        failure?.let { return Result.failure(it) }
        words.value = words.value.filterNot { it.text == word.text } + word
        return Result.success(Unit)
    }

    override suspend fun removeAll(): Result<Unit> {
        failure?.let { return Result.failure(it) }
        words.value = emptyList()
        return Result.success(Unit)
    }

    override suspend fun remove(word: String): Result<Unit> {
        failure?.let { return Result.failure(it) }
        words.value = words.value.filterNot { it.text == word }
        return Result.success(Unit)
    }

    override suspend fun setReminder(word: SavedWord, reminder: WordReminder): Result<Unit> {
        failure?.let { return Result.failure(it) }
        val saved = words.value.find { it.text == word.text } ?: word
        words.value = words.value.filterNot { it.text == word.text } + saved.copy(reminder = reminder)
        return Result.success(Unit)
    }

    override suspend fun clearReminder(word: String): Result<Unit> {
        failure?.let { return Result.failure(it) }
        words.value = words.value.map { if (it.text == word) it.copy(reminder = null) else it }
        return Result.success(Unit)
    }

    override suspend fun clearAllReminders(): Result<Unit> {
        failure?.let { return Result.failure(it) }
        words.value = words.value.map { it.copy(reminder = null) }
        return Result.success(Unit)
    }
}
