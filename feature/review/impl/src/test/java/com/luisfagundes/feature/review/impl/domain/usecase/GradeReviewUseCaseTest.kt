package com.luisfagundes.feature.review.impl.domain.usecase

import com.luisfagundes.feature.review.impl.domain.model.ReviewStage
import com.luisfagundes.feature.review.impl.domain.model.stage
import com.luisfagundes.feature.review.impl.tools.FakeReviewRepository
import com.luisfagundes.feature.review.impl.tools.fixedClock
import com.luisfagundes.feature.review.impl.tools.now
import com.luisfagundes.feature.review.impl.tools.reviewWord
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class GradeReviewUseCaseTest {

    private val repository = FakeReviewRepository()
    private val grade = GradeReviewUseCase(repository, fixedClock)

    @Test
    fun `a remembered new word comes back later than a forgotten one`() = runTest {
        // When
        grade(reviewWord("remembered"), remembered = true)
        grade(reviewWord("forgotten"), remembered = false)

        // Then
        val (remembered, forgotten) = repository.saved.map { it.second }
        assertTrue(forgotten.dueAt >= now + Duration.ofDays(1))
        assertTrue(remembered.dueAt > forgotten.dueAt)
        assertEquals(1, remembered.consecutiveCorrect)
        assertEquals(0, forgotten.consecutiveCorrect)
    }

    @Test
    fun `remembering again lengthens the interval and moves the word to recall`() = runTest {
        // Given
        val word = reviewWord("word", dueIn = Duration.ZERO, consecutiveCorrect = 1)

        // When
        grade(word, remembered = true)

        // Then
        val progress = repository.saved.single().second
        assertTrue(progress.stability > checkNotNull(word.progress).stability)
        assertEquals(ReviewStage.RECALL, word.copy(progress = progress).stage)
    }

    @Test
    fun `forgetting moves the word back to recognition`() = runTest {
        // Given
        val word = reviewWord("word", dueIn = Duration.ZERO, consecutiveCorrect = 3)

        // When
        grade(word, remembered = false)

        // Then
        val progress = repository.saved.single().second
        assertEquals(ReviewStage.RECOGNITION, word.copy(progress = progress).stage)
    }

    @Test
    fun `reports a failed save`() = runTest {
        // Given
        repository.saveFailure = IllegalStateException("disk full")

        // When & Then
        assertTrue(grade(reviewWord("word"), remembered = true).isFailure)
    }
}
