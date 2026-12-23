package com.luisfagundes.feature.review.impl.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.luisfagundes.core.common.presentation.arch.viewmodel.ViewModel
import com.luisfagundes.core.common.speech.WordSpeaker
import com.luisfagundes.core.common.tools.ResourceProvider
import com.luisfagundes.core.common.tools.safeRunCatching
import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import com.luisfagundes.core.dictionary.domain.repository.ReviewRepository
import com.luisfagundes.feature.review.impl.R
import com.luisfagundes.feature.review.impl.domain.model.stage
import com.luisfagundes.feature.review.impl.domain.usecase.BuildRecallPromptUseCase
import com.luisfagundes.feature.review.impl.domain.usecase.BuildReviewSessionUseCase
import com.luisfagundes.feature.review.impl.domain.usecase.GradeReviewUseCase
import com.luisfagundes.feature.review.impl.presentation.effect.ReviewSessionEffect
import com.luisfagundes.feature.review.impl.presentation.event.ReviewSessionEvent
import com.luisfagundes.feature.review.impl.presentation.state.ReviewCard
import com.luisfagundes.feature.review.impl.presentation.state.ReviewSessionState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
internal class ReviewSessionViewModel @Inject constructor(
    private val repository: ReviewRepository,
    private val buildSession: BuildReviewSessionUseCase,
    private val gradeReview: GradeReviewUseCase,
    private val buildRecallPrompt: BuildRecallPromptUseCase,
    private val wordSpeaker: WordSpeaker,
    private val resourceProvider: ResourceProvider,
) : ViewModel<ReviewSessionState, ReviewSessionEvent, ReviewSessionEffect>(
    initialState = ReviewSessionState.Loading
) {
    // The word being asked is first; a missed one goes to the back until it is remembered.
    private val queue = ArrayDeque<ReviewWord>()

    // Whether each word was remembered on its first answer, the only one that is scheduled.
    private val firstAnswers = linkedMapOf<String, Boolean>()
    private var total = 0
    private var turn = 0
    private var loadJob: Job? = null
    private var answerJob: Job? = null
    private var speechJob: Job? = null

    override fun dispatchEvent(event: ReviewSessionEvent) {
        when (event) {
            is ReviewSessionEvent.OnLoad -> {
                // The screen re-sends OnLoad when shown again; keep the running session.
                if (loadJob == null || getCurrentState() is ReviewSessionState.Error) load()
            }
            is ReviewSessionEvent.OnPracticeMoreClick -> load()
            is ReviewSessionEvent.OnRevealClick -> updateCard { it.copy(isRevealed = true) }
            is ReviewSessionEvent.OnRememberedClick -> gradeRevealed(remembered = true)
            is ReviewSessionEvent.OnForgotClick -> gradeRevealed(remembered = false)
            is ReviewSessionEvent.OnCheckClick -> updateCard {
                if (it.isCorrect != null) it else it.copy(isCorrect = it.prompt.accepts(event.answer))
            }
            is ReviewSessionEvent.OnContinueClick -> currentCard()?.isCorrect?.let(::answer)
            is ReviewSessionEvent.OnOverrideClick -> {
                if (currentCard()?.isCorrect == false) answer(remembered = true)
            }
            is ReviewSessionEvent.OnPlayAudioClick -> speak()
            is ReviewSessionEvent.OnWordClick -> sendEffect {
                ReviewSessionEffect.NavigateToWordDetail(event.word)
            }
            is ReviewSessionEvent.OnCloseClick -> sendEffect { ReviewSessionEffect.NavigateBack }
        }
    }

    override fun onCleared() {
        wordSpeaker.release()
        super.onCleared()
    }

    private fun load() {
        if (loadJob?.isActive == true) return
        setState { ReviewSessionState.Loading }
        loadJob = viewModelScope.launch {
            safeRunCatching { buildSession(repository.observeReviewWords().first()).words }
                .onSuccess { words ->
                    queue.clear()
                    queue.addAll(words)
                    firstAnswers.clear()
                    total = words.size
                    showNext()
                }
                .onFailure {
                    val message = resourceProvider.getString(R.string.review_load_error)
                    setState { ReviewSessionState.Error(message) }
                }
        }
    }

    private fun gradeRevealed(remembered: Boolean) {
        if (currentCard()?.isRevealed == true) answer(remembered)
    }

    private fun answer(remembered: Boolean) {
        if (answerJob?.isActive == true) return
        val current = queue.firstOrNull() ?: return
        answerJob = viewModelScope.launch {
            val word = current.word.text
            if (word !in firstAnswers) {
                // On failure the card stays, so the same answer can be given again.
                if (gradeReview(current, remembered).isFailure) {
                    val message = resourceProvider.getString(R.string.review_save_error)
                    sendEffect { ReviewSessionEffect.ShowMessage(message) }
                    return@launch
                }
                firstAnswers[word] = remembered
            }
            speechJob?.cancel()
            queue.removeFirst()
            if (!remembered) {
                val missed = current.progress?.copy(consecutiveCorrect = 0)
                queue.addLast(current.copy(progress = missed))
            }
            dropRemovedWords()
            showNext()
        }
    }

    // A word can be deleted while its turn is still to come.
    private suspend fun dropRemovedWords() {
        safeRunCatching { repository.observeReviewWords().first() }.onSuccess { words ->
            val saved = words.mapTo(mutableSetOf()) { it.word.text }
            val sizeBefore = queue.size
            queue.removeAll { it.word.text !in saved }
            total -= sizeBefore - queue.size
        }
    }

    private suspend fun showNext() {
        val next = queue.firstOrNull() ?: return showSummary()
        val card = ReviewCard(
            turn = ++turn,
            word = next.word.text,
            partOfSpeech = next.word.partOfSpeech,
            definition = next.word.definition,
            example = next.word.example,
            stage = next.stage,
            prompt = buildRecallPrompt(next.word),
        )
        setState {
            ReviewSessionState.Question(card, completed = total - queue.size, total = total)
        }
    }

    private suspend fun showSummary() {
        val hasMore = safeRunCatching {
            buildSession(repository.observeReviewWords().first()).words.isNotEmpty()
        }.getOrDefault(false)
        setState {
            ReviewSessionState.Summary(
                reviewed = firstAnswers.size,
                remembered = firstAnswers.count { it.value },
                toPractice = firstAnswers.filterValues { remembered -> !remembered }.keys.toList(),
                hasMore = hasMore,
            )
        }
    }

    private fun speak() {
        val card = currentCard() ?: return
        speechJob?.cancel()
        // A failed playback changes nothing; the card stays usable.
        speechJob = viewModelScope.launch { wordSpeaker.speak(card.word) }
    }

    private fun currentCard() = (getCurrentState() as? ReviewSessionState.Question)?.card

    private fun updateCard(transform: (ReviewCard) -> ReviewCard) {
        setStateOf<ReviewSessionState.Question> { it.copy(card = transform(it.card)) }
    }
}
