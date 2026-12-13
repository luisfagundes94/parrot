package com.luisfagundes.feature.saved.impl.tools

import com.luisfagundes.core.dictionary.domain.model.SavedWord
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

    override fun observeIsSaved(word: String): Flow<Boolean> =
        words.map { list -> list.any { it.word == word } }

    override suspend fun save(word: SavedWord): Result<Unit> {
        failure?.let { return Result.failure(it) }
        words.value = words.value.filterNot { it.word == word.word } + word
        return Result.success(Unit)
    }

    override suspend fun removeAll(): Result<Unit> {
        failure?.let { return Result.failure(it) }
        words.value = emptyList()
        return Result.success(Unit)
    }

    override suspend fun remove(word: String): Result<Unit> {
        failure?.let { return Result.failure(it) }
        words.value = words.value.filterNot { it.word == word }
        return Result.success(Unit)
    }
}

