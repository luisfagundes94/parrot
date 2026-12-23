package com.luisfagundes.core.dictionary.data.repository

import com.luisfagundes.core.dictionary.data.local.SavedWordDao
import com.luisfagundes.core.dictionary.data.local.SavedWordEntity
import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.model.Definition
import com.luisfagundes.core.dictionary.domain.model.Meaning
import com.luisfagundes.core.dictionary.domain.model.WordEntry
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class SavedWordRepositoryImplTest {

    private val dao = FakeSavedWordDao()
    private var now = 1L
    private val reminder = Reminder(ReminderFrequency.WEEKLY, LocalTime.of(9, 30))
    private val repository = SavedWordRepositoryImpl(dao, Json, clock = { now })

    private val entries = listOf(
        WordEntry(
            word = "word",
            phonetic = "/wɜːd/",
            audioUrl = "https://example.com/word.mp3",
            meanings = listOf(
                Meaning("noun", listOf(Definition("x", "A word.")), listOf("term"), emptyList()),
            ),
        ),
    )

    @Test
    fun `save keeps everything of the word`() = runTest {
        // When
        repository.save(SavedWord("word", "noun", "x", entries = entries))

        // Then
        assertEquals(entries, repository.getSavedWord("word").getOrThrow()?.entries)
    }

    @Test
    fun `setReminder without entries keeps the stored ones`() = runTest {
        // Given
        repository.save(SavedWord("word", "noun", "x", entries = entries))

        // When
        repository.setReminder(SavedWord("word", "noun", "x"), reminder)

        // Then
        assertEquals(entries, repository.getSavedWord("word").getOrThrow()?.entries)
    }

    @Test
    fun `save stores the word normalized and exposes it as saved`() = runTest {
        val result = repository.save(SavedWord("  Serendipity ", "noun", "A happy accident."))

        assertTrue(result.isSuccess)
        assertEquals(
            listOf(SavedWord("serendipity", "noun", "A happy accident.")),
            repository.observeSavedWords().first(),
        )
        assertTrue(repository.observeSavedWord("SERENDIPITY").first() != null)
    }

    @Test
    fun `save keeps the example sentence`() = runTest {
        // When
        repository.save(SavedWord("word", "noun", "x", example = "A word."))

        // Then
        assertEquals("A word.", repository.getSavedWord("word").getOrThrow()?.example)
    }

    @Test
    fun `observeSavedWords lists the most recently saved word first`() = runTest {
        repository.save(SavedWord("first", "noun", "One."))
        now = 2L
        repository.save(SavedWord("second", "noun", "Two."))

        assertEquals(listOf("second", "first"), repository.observeSavedWords().first().map { it.text })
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
        assertNull(repository.observeSavedWord("word").first())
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
    fun `setReminder saves an unsaved word with its reminder`() = runTest {
        // When
        val result = repository.setReminder(SavedWord(" Word ", "noun", "x"), reminder)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(
            SavedWord("word", "noun", "x", reminder),
            repository.getSavedWord("WORD").getOrThrow(),
        )
    }

    @Test
    fun `setReminder stores the reminder as interval and minute of day`() = runTest {
        // When
        repository.setReminder(SavedWord("word", "noun", "x"), reminder)

        // Then
        val entity = dao.get("word")
        assertEquals(7L, entity?.reminderIntervalDays)
        assertEquals(9 * 60 + 30, entity?.reminderMinuteOfDay)
    }

    @Test
    fun `an unknown stored interval reads as no reminder`() = runTest {
        // Given
        repository.save(SavedWord("word", "noun", "x"))
        dao.updateReminder("word", intervalDays = 3, minuteOfDay = 9 * 60)

        // When / Then
        assertNull(repository.getSavedWord("word").getOrThrow()?.reminder)
    }

    @Test
    fun `setReminder replaces the definition of an already saved word`() = runTest {
        // Given
        repository.save(SavedWord("word", "noun", "Original.", example = "Old."))

        // When
        repository.setReminder(SavedWord("word", "verb", "Other.", example = "New."), reminder)

        // Then
        assertEquals(
            SavedWord("word", "verb", "Other.", reminder, "New."),
            repository.getSavedWord("word").getOrThrow(),
        )
    }

    @Test
    fun `clearReminder removes the reminder and keeps the word`() = runTest {
        // Given
        repository.setReminder(SavedWord("word", "noun", "x"), reminder)

        // When
        repository.clearReminder(" Word ")

        // Then
        assertEquals(SavedWord("word", "noun", "x"), repository.getSavedWord("word").getOrThrow())
    }

    @Test
    fun `clearAllReminders removes every reminder and keeps the words`() = runTest {
        // Given
        repository.setReminder(SavedWord("first", "noun", "One."), reminder)
        repository.setReminder(SavedWord("second", "noun", "Two."), reminder)

        // When
        val result = repository.clearAllReminders()

        // Then
        assertTrue(result.isSuccess)
        val words = repository.observeSavedWords().first()
        assertEquals(2, words.size)
        assertTrue(words.all { it.reminder == null })
    }

    @Test
    fun `reminder operations report dao failures`() = runTest {
        // Given
        dao.failure = IllegalStateException("disk full")

        // When / Then
        assertTrue(repository.getSavedWord("word").isFailure)
        assertTrue(repository.setReminder(SavedWord("word", "noun", "x"), reminder).isFailure)
        assertTrue(repository.clearReminder("word").isFailure)
        assertTrue(repository.clearAllReminders().isFailure)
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

    override fun observe(word: String): Flow<SavedWordEntity?> =
        entities.map { list -> list.find { it.word == word } }

    override suspend fun get(word: String): SavedWordEntity? {
        failure?.let { throw it }
        return entities.value.find { it.word == word }
    }

    override suspend fun insertIfAbsent(entity: SavedWordEntity) {
        failure?.let { throw it }
        if (entities.value.none { it.word == entity.word }) entities.value += entity
    }

    override suspend fun updateReminder(word: String, intervalDays: Long?, minuteOfDay: Int?) {
        failure?.let { throw it }
        entities.value = entities.value.map {
            if (it.word != word) return@map it
            it.copy(reminderIntervalDays = intervalDays, reminderMinuteOfDay = minuteOfDay)
        }
    }

    override suspend fun updateDefinition(
        word: String,
        partOfSpeech: String,
        definition: String,
        example: String?,
        entriesJson: String?,
    ) {
        failure?.let { throw it }
        entities.value = entities.value.map {
            if (it.word != word) return@map it
            it.copy(
                partOfSpeech = partOfSpeech,
                definition = definition,
                example = example,
                entriesJson = entriesJson ?: it.entriesJson,
            )
        }
    }

    override suspend fun clearAllReminders() {
        failure?.let { throw it }
        entities.value = entities.value.map {
            it.copy(reminderIntervalDays = null, reminderMinuteOfDay = null)
        }
    }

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
