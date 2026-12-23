package com.luisfagundes.feature.search.impl.tools

import com.luisfagundes.core.dictionary.domain.model.Word
import com.luisfagundes.core.dictionary.domain.model.WordNotFoundException
import com.luisfagundes.core.dictionary.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

internal class FakeDictionaryRepository : DictionaryRepository {
    override suspend fun search(word: String): Result<Word> =
        Result.failure(WordNotFoundException(word))

    override fun getRecentlyLookedUpWords(): Flow<List<Word>> = emptyFlow()
}
