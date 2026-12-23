package com.luisfagundes.core.dictionary.domain.repository

import com.luisfagundes.core.dictionary.domain.model.ReviewProgress
import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import kotlinx.coroutines.flow.Flow

interface ReviewRepository {
    /** Emits every saved word with its progress, every time either of them changes. */
    fun observeReviewWords(): Flow<List<ReviewWord>>

    /** Does nothing when [word] is no longer saved. */
    suspend fun saveProgress(word: String, progress: ReviewProgress): Result<Unit>
}
