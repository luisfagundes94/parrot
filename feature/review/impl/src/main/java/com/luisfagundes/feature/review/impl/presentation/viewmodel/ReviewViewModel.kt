package com.luisfagundes.feature.review.impl.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.luisfagundes.core.common.presentation.arch.viewmodel.ViewModel
import com.luisfagundes.core.common.tools.ResourceProvider
import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import com.luisfagundes.core.dictionary.domain.repository.ReviewRepository
import com.luisfagundes.feature.review.impl.R
import com.luisfagundes.feature.review.impl.domain.usecase.BuildReviewSessionUseCase
import com.luisfagundes.feature.review.impl.presentation.effect.ReviewEffect
import com.luisfagundes.feature.review.impl.presentation.event.ReviewEvent
import com.luisfagundes.feature.review.impl.presentation.state.ReviewState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@HiltViewModel
internal class ReviewViewModel @Inject constructor(
    private val repository: ReviewRepository,
    private val buildSession: BuildReviewSessionUseCase,
    private val resourceProvider: ResourceProvider,
    private val clock: Clock,
) : ViewModel<ReviewState, ReviewEvent, ReviewEffect>(
    initialState = ReviewState.Loading
) {
    private var observeJob: Job? = null

    override fun dispatchEvent(event: ReviewEvent) {
        when (event) {
            is ReviewEvent.OnLoad -> observeWords()
            is ReviewEvent.OnStartClick -> sendEffect { ReviewEffect.NavigateToSession }
            is ReviewEvent.OnSearchClick -> sendEffect { ReviewEffect.NavigateToSearch }
        }
    }

    // Collects again every time the screen is shown: what is due also changes with the date.
    private fun observeWords() {
        observeJob?.cancel()
        if (getCurrentState() is ReviewState.Error) setState { ReviewState.Loading }
        observeJob = viewModelScope.launch {
            repository.observeReviewWords()
                .catch {
                    val message = resourceProvider.getString(R.string.review_load_error)
                    setState { ReviewState.Error(message) }
                }
                .collect { words -> setState { words.toState() } }
        }
    }

    private fun List<ReviewWord>.toState(): ReviewState {
        if (isEmpty()) return ReviewState.NoSavedWords

        val queue = buildSession(this)
        if (queue.words.isEmpty()) {
            val nextDay = checkNotNull(queue.nextDueAt).atZone(clock.zone).toLocalDate()
            return ReviewState.CaughtUp(
                ChronoUnit.DAYS.between(LocalDate.now(clock), nextDay).toInt()
            )
        }
        val newCount = queue.words.count { it.progress == null }
        return ReviewState.Ready(newCount = newCount, reviewCount = queue.words.size - newCount)
    }
}
