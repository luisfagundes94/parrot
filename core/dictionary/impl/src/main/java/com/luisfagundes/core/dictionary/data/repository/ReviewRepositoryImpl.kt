package com.luisfagundes.core.dictionary.data.repository

import com.luisfagundes.core.common.tools.safeRunCatching
import com.luisfagundes.core.dictionary.data.local.ReviewDao
import com.luisfagundes.core.dictionary.data.local.WordReviewEntity
import com.luisfagundes.core.dictionary.data.local.toDomain
import com.luisfagundes.core.dictionary.domain.model.ReviewProgress
import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import com.luisfagundes.core.dictionary.domain.repository.ReviewRepository
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class ReviewRepositoryImpl @Inject constructor(
    private val dao: ReviewDao,
) : ReviewRepository {

    override fun observeReviewWords(): Flow<List<ReviewWord>> =
        dao.observeAll().map { words -> words.map { it.toDomain() } }

    override suspend fun saveProgress(word: String, progress: ReviewProgress): Result<Unit> =
        safeRunCatching {
            dao.upsertIfSaved(progress.toEntity(word.trim().lowercase(Locale.ROOT)))
        }

    private fun ReviewProgress.toEntity(word: String) = WordReviewEntity(
        word = word,
        stability = stability,
        difficulty = difficulty,
        dueAtMillis = dueAt.toEpochMilli(),
        lastReviewedAtMillis = lastReviewedAt.toEpochMilli(),
        consecutiveCorrect = consecutiveCorrect,
    )
}
