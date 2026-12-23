package com.luisfagundes.feature.review.impl.presentation.viewmodel

import app.cash.turbine.test
import com.luisfagundes.feature.review.impl.domain.usecase.BuildReviewSessionUseCase
import com.luisfagundes.feature.review.impl.presentation.effect.ReviewEffect
import com.luisfagundes.feature.review.impl.presentation.event.ReviewEvent
import com.luisfagundes.feature.review.impl.presentation.state.ReviewState
import com.luisfagundes.feature.review.impl.tools.FakeResourceProvider
import com.luisfagundes.feature.review.impl.tools.FakeReviewRepository
import com.luisfagundes.feature.review.impl.tools.MainDispatcherExtension
import com.luisfagundes.feature.review.impl.tools.fixedClock
import com.luisfagundes.feature.review.impl.tools.reviewWord
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

internal class ReviewViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    private val repository = FakeReviewRepository()
    private val viewModel = ReviewViewModel(
        repository,
        BuildReviewSessionUseCase(fixedClock),
        FakeResourceProvider(),
        fixedClock,
    )

    @Test
    fun `starts in loading state`() {
        assertEquals(ReviewState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `shows that there are no saved words`() {
        // When
        viewModel.dispatchEvent(ReviewEvent.OnLoad)

        // Then
        assertEquals(ReviewState.NoSavedWords, viewModel.uiState.value)
    }

    @Test
    fun `counts new and due words`() {
        // Given
        repository.words.value = listOf(
            reviewWord("new"),
            reviewWord("due", dueIn = Duration.ofDays(-1)),
        )

        // When
        viewModel.dispatchEvent(ReviewEvent.OnLoad)

        // Then
        assertEquals(ReviewState.Ready(newCount = 1, reviewCount = 1), viewModel.uiState.value)
    }

    @Test
    fun `tells when the next word is due once caught up`() {
        // Given
        repository.words.value = listOf(reviewWord("later", dueIn = Duration.ofDays(3)))

        // When
        viewModel.dispatchEvent(ReviewEvent.OnLoad)

        // Then
        assertEquals(ReviewState.CaughtUp(daysUntilNextReview = 3), viewModel.uiState.value)
    }

    @Test
    fun `shows an error and recovers on retry`() {
        // Given
        repository.observeFailure = IllegalStateException("broken")
        viewModel.dispatchEvent(ReviewEvent.OnLoad)
        assertInstanceOf(ReviewState.Error::class.java, viewModel.uiState.value)

        // When
        repository.observeFailure = null
        viewModel.dispatchEvent(ReviewEvent.OnLoad)

        // Then
        assertEquals(ReviewState.NoSavedWords, viewModel.uiState.value)
    }

    @Test
    fun `OnStartClick opens the session`() = runTest {
        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(ReviewEvent.OnStartClick)

            // Then
            assertEquals(ReviewEffect.NavigateToSession, awaitItem())
        }
    }
}
