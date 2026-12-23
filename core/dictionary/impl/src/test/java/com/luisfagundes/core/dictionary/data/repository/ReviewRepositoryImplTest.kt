package com.luisfagundes.core.dictionary.data.repository

import com.luisfagundes.core.dictionary.domain.model.fakeWord
import com.luisfagundes.core.dictionary.domain.model.Definition
import com.luisfagundes.core.dictionary.domain.model.ChosenDefinition
import com.luisfagundes.core.dictionary.data.local.ReviewDao
import com.luisfagundes.core.dictionary.data.local.SavedWordEntity
import com.luisfagundes.core.dictionary.data.local.SavedWordWithReview
import com.luisfagundes.core.dictionary.data.local.WordReviewEntity
import com.luisfagundes.core.dictionary.domain.model.ReviewProgress
import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import com.luisfagundes.core.dictionary.domain.model.Word
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class ReviewRepositoryImplTest {

    private val dao = FakeReviewDao()
    private val repository = ReviewRepositoryImpl(dao)
    private val progress = ReviewProgress(
        stability = 2.5,
        difficulty = 5.0,
        dueAt = Instant.ofEpochMilli(2_000),
        lastReviewedAt = Instant.ofEpochMilli(1_000),
        consecutiveCorrect = 1,
    )

    @Test
    fun `a word that was never reviewed has no progress`() = runTest {
        // Given
        dao.save("word", example = "A word.")

        // When & Then
        assertEquals(
            listOf(ReviewWord(
                    fakeWord.copy(
                        text = "word",
                        chosen = ChosenDefinition("noun", Definition("x", "A word.")),
                    ),
                )),
            repository.observeReviewWords().first(),
        )
    }

    @Test
    fun `saveProgress stores the progress under the normalized word`() = runTest {
        // Given
        dao.save("word")

        // When
        val result = repository.saveProgress(" Word ", progress)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(progress, repository.observeReviewWords().first().single().progress)
    }

    @Test
    fun `saveProgress ignores a word that is no longer saved`() = runTest {
        // When
        val result = repository.saveProgress("word", progress)

        // Then
        assertTrue(result.isSuccess)
        assertTrue(dao.reviews.isEmpty())
    }

    @Test
    fun `saveProgress reports dao failures`() = runTest {
        // Given
        dao.save("word")
        dao.failure = IllegalStateException("disk full")

        // When & Then
        assertTrue(repository.saveProgress("word", progress).isFailure)
    }
}

private class FakeReviewDao : ReviewDao {
    private val words = MutableStateFlow<List<SavedWordEntity>>(emptyList())
    val reviews = mutableMapOf<String, WordReviewEntity>()
    var failure: Throwable? = null

    fun save(word: String, example: String? = null) {
        words.value += SavedWordEntity(word, "noun", "x", savedAtMillis = 1, example = example)
    }

    override fun observeAll(): Flow<List<SavedWordWithReview>> =
        words.map { list -> list.map { SavedWordWithReview(it, reviews[it.word]) } }

    override suspend fun isSaved(word: String): Boolean = words.value.any { it.word == word }

    override suspend fun upsert(entity: WordReviewEntity) {
        failure?.let { throw it }
        reviews[entity.word] = entity
    }
}
