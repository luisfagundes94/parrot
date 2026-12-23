package com.luisfagundes.core.dictionary.data.repository

import com.luisfagundes.core.common.tools.safeRunCatching
import com.luisfagundes.core.dictionary.data.local.SavedWordDao
import com.luisfagundes.core.dictionary.data.local.SavedWordEntity
import com.luisfagundes.core.dictionary.data.local.toDomain
import com.luisfagundes.core.dictionary.data.local.toEntriesJson
import com.luisfagundes.core.dictionary.data.local.toMinuteOfDay
import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

internal class SavedWordRepositoryImpl(
    private val dao: SavedWordDao,
    private val json: Json,
    private val clock: () -> Long,
) : SavedWordRepository {

    @Inject
    constructor(dao: SavedWordDao, json: Json) : this(dao, json, System::currentTimeMillis)

    override fun observeSavedWords(): Flow<List<SavedWord>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain(json) } }

    override fun observeSavedWord(word: String): Flow<SavedWord?> =
        dao.observe(word.normalized()).map { it?.toDomain(json) }

    override suspend fun getSavedWord(word: String): Result<SavedWord?> = safeRunCatching {
        dao.get(word.normalized())?.toDomain(json)
    }

    override suspend fun save(word: SavedWord): Result<Unit> = safeRunCatching {
        dao.upsert(word.toEntity())
    }

    override suspend fun remove(word: String): Result<Unit> = safeRunCatching {
        dao.delete(word.normalized())
    }

    override suspend fun removeAll(): Result<Unit> = safeRunCatching {
        dao.deleteAll()
    }

    override suspend fun setReminder(word: SavedWord, reminder: Reminder): Result<Unit> =
        safeRunCatching {
            dao.insertIfAbsent(word.toEntity())
            dao.updateDefinition(
                word = word.text.normalized(),
                partOfSpeech = word.partOfSpeech,
                definition = word.definition,
                example = word.example,
                entriesJson = word.entries.toEntriesJson(json),
            )
            dao.updateReminder(
                word = word.text.normalized(),
                intervalDays = reminder.frequency.days,
                minuteOfDay = reminder.time.toMinuteOfDay(),
            )
        }

    override suspend fun clearReminder(word: String): Result<Unit> = safeRunCatching {
        dao.updateReminder(word.normalized(), intervalDays = null, minuteOfDay = null)
    }

    override suspend fun clearAllReminders(): Result<Unit> = safeRunCatching {
        dao.clearAllReminders()
    }

    private fun SavedWord.toEntity() = SavedWordEntity(
        word = text.normalized(),
        partOfSpeech = partOfSpeech,
        definition = definition,
        savedAtMillis = clock(),
        example = example,
        entriesJson = entries.toEntriesJson(json),
    )

    private fun String.normalized() = trim().lowercase(Locale.ROOT)
}
