package com.luisfagundes.feature.reminder.impl.tools

import com.luisfagundes.core.dictionary.domain.model.Definition
import com.luisfagundes.core.dictionary.domain.model.Meaning
import com.luisfagundes.core.dictionary.domain.model.WordEntry
import com.luisfagundes.core.dictionary.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal class FakeDictionaryRepository : DictionaryRepository {
    var failure: Throwable? = null

    override suspend fun search(word: String): Result<List<WordEntry>> {
        failure?.let { return Result.failure(it) }
        val meanings = listOf(
            meaning("noun", Definition("First definition.", "An example.")),
            meaning("verb", Definition("Second definition.", null))
        )
        return Result.success(listOf(WordEntry(word, null, null, meanings)))
    }

    override fun getRecentlyLookedUpWords(): Flow<List<WordEntry>> = flowOf(emptyList())

    private fun meaning(partOfSpeech: String, definition: Definition) =
        Meaning(partOfSpeech, listOf(definition), emptyList(), emptyList())
}
