package com.luisfagundes.feature.review.impl.presentation.viewmodel

import app.cash.turbine.test
import com.luisfagundes.feature.review.impl.domain.model.ReviewStage
import com.luisfagundes.feature.review.impl.domain.usecase.BuildRecallPromptUseCase
import com.luisfagundes.feature.review.impl.domain.usecase.BuildReviewSessionUseCase
import com.luisfagundes.feature.review.impl.domain.usecase.GradeReviewUseCase
import com.luisfagundes.feature.review.impl.presentation.effect.ReviewSessionEffect
import com.luisfagundes.feature.review.impl.presentation.event.ReviewSessionEvent
import com.luisfagundes.feature.review.impl.presentation.state.ReviewSessionState
import com.luisfagundes.feature.review.impl.tools.FakeResourceProvider
import com.luisfagundes.feature.review.impl.tools.FakeReviewRepository
import com.luisfagundes.feature.review.impl.tools.FakeWordSpeaker
import com.luisfagundes.feature.review.impl.tools.MainDispatcherExtension
import com.luisfagundes.feature.review.impl.tools.fixedClock
import com.luisfagundes.feature.review.impl.tools.reviewWord
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

internal class ReviewSessionViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    private val repository = FakeReviewRepository()
    private val speaker = FakeWordSpeaker()
    private val viewModel = ReviewSessionViewModel(
        repository,
        BuildReviewSessionUseCase(fixedClock),
        GradeReviewUseCase(repository, fixedClock),
        BuildRecallPromptUseCase(),
        speaker,
        FakeResourceProvider(),
    )

    private val card get() = (viewModel.uiState.value as ReviewSessionState.Question).card

    @Test
    fun `a missed word comes back and only its first answer is saved`() {
        // Given
        load("second", "first")
        assertEquals("first", card.word)

        // When
        revealAnd(ReviewSessionEvent.OnForgotClick)
        revealAnd(ReviewSessionEvent.OnRememberedClick)

        // Then
        assertEquals("first", card.word)

        // When
        revealAnd(ReviewSessionEvent.OnRememberedClick)

        // Then
        assertEquals(listOf("first", "second"), repository.saved.map { it.first })
        assertEquals(
            ReviewSessionState.Summary(
                reviewed = 2,
                remembered = 1,
                toPractice = listOf("first"),
                hasMore = false,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `cannot grade before the meaning is revealed`() {
        // Given
        load("word")

        // When
        viewModel.dispatchEvent(ReviewSessionEvent.OnRememberedClick)

        // Then
        assertTrue(repository.saved.isEmpty())
    }

    @Test
    fun `checks a typed answer and saves it on continue`() {
        // Given
        loadRecall()
        assertEquals(ReviewStage.RECALL, card.stage)

        // When
        viewModel.dispatchEvent(ReviewSessionEvent.OnCheckClick("Word "))

        // Then
        assertEquals(true, card.isCorrect)
        assertTrue(repository.saved.isEmpty())

        // When
        viewModel.dispatchEvent(ReviewSessionEvent.OnContinueClick)

        // Then
        assertEquals(3, repository.saved.single().second.consecutiveCorrect)
    }

    @Test
    fun `a wrong answer can be marked as right`() {
        // Given
        loadRecall()
        viewModel.dispatchEvent(ReviewSessionEvent.OnCheckClick("wrod"))
        assertEquals(false, card.isCorrect)

        // When
        viewModel.dispatchEvent(ReviewSessionEvent.OnOverrideClick)

        // Then
        assertEquals(3, repository.saved.single().second.consecutiveCorrect)
        assertInstanceOf(ReviewSessionState.Summary::class.java, viewModel.uiState.value)
    }

    @Test
    fun `a wrong answer brings the word back for recognition`() {
        // Given
        loadRecall()
        viewModel.dispatchEvent(ReviewSessionEvent.OnCheckClick("no"))

        // When
        viewModel.dispatchEvent(ReviewSessionEvent.OnContinueClick)

        // Then
        assertEquals(ReviewStage.RECOGNITION, card.stage)
    }

    @Test
    fun `keeps the card and warns when saving fails`() = runTest {
        // Given
        load("word")
        repository.saveFailure = IllegalStateException("disk full")

        viewModel.uiEffect.test {
            // When
            revealAnd(ReviewSessionEvent.OnRememberedClick)

            // Then
            assertInstanceOf(ReviewSessionEffect.ShowMessage::class.java, awaitItem())
            assertEquals("word", card.word)
        }
    }

    @Test
    fun `skips a word deleted during the session`() {
        // Given
        load("deleted", "first")
        repository.words.value = repository.words.value.filter { it.word.text == "first" }

        // When
        revealAnd(ReviewSessionEvent.OnRememberedClick)

        // Then
        val summary = viewModel.uiState.value as ReviewSessionState.Summary
        assertEquals(1, summary.reviewed)
    }

    @Test
    fun `offers more when words are still waiting`() {
        // Given
        repository.words.value = List(6) { reviewWord("word$it") }
        viewModel.dispatchEvent(ReviewSessionEvent.OnLoad)

        // When
        repeat(5) { revealAnd(ReviewSessionEvent.OnRememberedClick) }

        // Then
        assertTrue((viewModel.uiState.value as ReviewSessionState.Summary).hasMore)

        // When
        viewModel.dispatchEvent(ReviewSessionEvent.OnPracticeMoreClick)

        // Then
        assertEquals("word0", card.word)
    }

    @Test
    fun `shows an error when the words cannot be loaded`() {
        // Given
        repository.observeFailure = IllegalStateException("broken")

        // When
        viewModel.dispatchEvent(ReviewSessionEvent.OnLoad)

        // Then
        assertInstanceOf(ReviewSessionState.Error::class.java, viewModel.uiState.value)
    }

    @Test
    fun `speaks the current word`() {
        // Given
        load("word")

        // When
        viewModel.dispatchEvent(ReviewSessionEvent.OnPlayAudioClick)

        // Then
        assertEquals(listOf("word"), speaker.spoken)
    }

    // Words are listed most recently saved first, so the last one is asked first.
    private fun load(vararg words: String) {
        repository.words.value = words.map { reviewWord(it) }
        viewModel.dispatchEvent(ReviewSessionEvent.OnLoad)
    }

    private fun loadRecall() {
        repository.words.value =
            listOf(reviewWord("word", dueIn = Duration.ZERO, consecutiveCorrect = 2))
        viewModel.dispatchEvent(ReviewSessionEvent.OnLoad)
    }

    private fun revealAnd(answer: ReviewSessionEvent) {
        viewModel.dispatchEvent(ReviewSessionEvent.OnRevealClick)
        viewModel.dispatchEvent(answer)
    }
}
