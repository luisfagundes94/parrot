package com.luisfagundes.feature.review.impl.tools

import com.luisfagundes.core.dictionary.domain.model.ReviewProgress
import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import com.luisfagundes.core.dictionary.domain.repository.ReviewRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll

internal class FakeReviewRepository : ReviewRepository {
    val words = MutableStateFlow<List<ReviewWord>>(emptyList())
    val saved = mutableListOf<Pair<String, ReviewProgress>>()
    var observeFailure: Throwable? = null
    var saveFailure: Throwable? = null

    override fun observeReviewWords(): Flow<List<ReviewWord>> = flow {
        observeFailure?.let { throw it }
        emitAll(words)
    }

    override suspend fun saveProgress(word: String, progress: ReviewProgress): Result<Unit> {
        saveFailure?.let { return Result.failure(it) }
        saved += word to progress
        words.value = words.value.map {
            if (it.word.text == word) it.copy(progress = progress) else it
        }
        return Result.success(Unit)
    }
}
