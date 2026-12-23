package com.luisfagundes.feature.word.impl.tools

import com.luisfagundes.core.dictionary.domain.model.Word
import com.luisfagundes.core.dictionary.domain.model.WordNotFoundException
import com.luisfagundes.core.dictionary.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

internal class FakeDictionaryRepository : DictionaryRepository {
    var result: Result<Word> = Result.failure(WordNotFoundException(""))
    var searchCalls = 0

    override suspend fun search(word: String): Result<Word> {
        searchCalls++
        return result
    }

    override fun getRecentlyLookedUpWords(): Flow<List<Word>> = emptyFlow()
}
