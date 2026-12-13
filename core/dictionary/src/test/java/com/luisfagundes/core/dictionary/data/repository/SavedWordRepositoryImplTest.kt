package com.luisfagundes.core.dictionary.data.repository

import com.luisfagundes.core.dictionary.data.local.SavedWordDao
import com.luisfagundes.core.dictionary.data.local.SavedWordEntity
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class SavedWordRepositoryImplTest {

    private val dao = FakeSavedWordDao()
    private var now = 1L
    private val repository = SavedWordRepositoryImpl(dao, clock = { now })

    @Test
    fun `save stores the word normalized and exposes it as saved`() = runTest {
        val result = repository.save(SavedWord("  Serendipity ", "noun", "A happy accident."))

        assertTrue(result.isSuccess)
        assertEquals(
            listOf(SavedWord("serendipity", "noun", "A happy accident.")),
            repository.observeSavedWords().first(),
        )
        assertTrue(repository.observeIsSaved("SERENDIPITY").first())
    }

    @Test
    fun `observeSavedWords lists the most recently saved word first`() = runTest {
        repository.save(SavedWord("first", "noun", "One."))
        now = 2L
        repository.save(SavedWord("second", "noun", "Two."))

        assertEquals(listOf("second", "first"), repository.observeSavedWords().first().map { it.word })
    }

    @Test
    fun `saving the same word twice keeps a single entry`() = runTest {
        repository.save(SavedWord("word", "noun", "Old."))
        repository.save(SavedWord("Word", "noun", "New."))

        assertEquals(
            listOf(SavedWord("word", "noun", "New.")),
            repository.observeSavedWords().first(),
        )
    }

    @Test
    fun `remove deletes the word`() = runTest {
        repository.save(SavedWord("word", "noun", "A unit of language."))

        val result = repository.remove(" Word ")

        assertTrue(result.isSuccess)
        assertTrue(repository.observeSavedWords().first().isEmpty())
        assertFalse(repository.observeIsSaved("word").first())
    }

    @Test
    fun `removeAll deletes every word`() = runTest {
        repository.save(SavedWord("first", "noun", "One."))
        repository.save(SavedWord("second", "noun", "Two."))

        val result = repository.removeAll()

        assertTrue(result.isSuccess)
        assertTrue(repository.observeSavedWords().first().isEmpty())
    }

    @Test
    fun `save and remove report dao failures`() = runTest {
        dao.failure = IllegalStateException("disk full")

        assertTrue(repository.save(SavedWord("word", "noun", "x")).isFailure)
        assertTrue(repository.remove("word").isFailure)
        assertTrue(repository.removeAll().isFailure)
    }
}

private class FakeSavedWordDao : SavedWordDao {
    private val entities = MutableStateFlow<List<SavedWordEntity>>(emptyList())
    var failure: Throwable? = null

    override fun observeAll(): Flow<List<SavedWordEntity>> =
        entities.map { list -> list.sortedByDescending { it.savedAtMillis } }

    override fun observeIsSaved(word: String): Flow<Boolean> =
        entities.map { list -> list.any { it.word == word } }

    override suspend fun upsert(entity: SavedWordEntity) {
        failure?.let { throw it }
        entities.value = entities.value.filterNot { it.word == entity.word } + entity
    }

    override suspend fun deleteAll() {
        failure?.let { throw it }
        entities.value = emptyList()
    }

    override suspend fun delete(word: String) {
        failure?.let { throw it }
        entities.value = entities.value.filterNot { it.word == word }
    }
}
