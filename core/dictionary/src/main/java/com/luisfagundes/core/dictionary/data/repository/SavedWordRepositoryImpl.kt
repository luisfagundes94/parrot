package com.luisfagundes.core.dictionary.data.repository

import com.luisfagundes.core.common.tools.safeRunCatching
import com.luisfagundes.core.dictionary.data.local.SavedWordDao
import com.luisfagundes.core.dictionary.data.local.SavedWordEntity
import com.luisfagundes.core.dictionary.data.local.toDomain
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class SavedWordRepositoryImpl(
    private val dao: SavedWordDao,
    private val clock: () -> Long,
) : SavedWordRepository {

    @Inject
    constructor(dao: SavedWordDao) : this(dao, System::currentTimeMillis)

    override fun observeSavedWords(): Flow<List<SavedWord>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeIsSaved(word: String): Flow<Boolean> = dao.observeIsSaved(word.normalized())

    override suspend fun save(word: SavedWord): Result<Unit> = safeRunCatching {
        dao.upsert(
            SavedWordEntity(
                word = word.word.normalized(),
                partOfSpeech = word.partOfSpeech,
                definition = word.definition,
                savedAtMillis = clock(),
            ),
        )
    }

    override suspend fun remove(word: String): Result<Unit> = safeRunCatching {
        dao.delete(word.normalized())
    }

    override suspend fun removeAll(): Result<Unit> = safeRunCatching {
        dao.deleteAll()
    }

    private fun String.normalized() = trim().lowercase(Locale.ROOT)
}
