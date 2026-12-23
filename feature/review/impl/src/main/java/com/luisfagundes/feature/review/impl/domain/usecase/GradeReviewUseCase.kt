package com.luisfagundes.feature.review.impl.domain.usecase

import com.luisfagundes.core.dictionary.domain.model.ReviewProgress
import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import com.luisfagundes.core.dictionary.domain.repository.ReviewRepository
import io.github.openspacedrepetition.Card
import io.github.openspacedrepetition.Rating
import io.github.openspacedrepetition.Scheduler
import io.github.openspacedrepetition.State
import java.time.Clock
import java.time.Duration
import javax.inject.Inject

private const val DESIRED_RETENTION = 0.9

internal class GradeReviewUseCase @Inject constructor(
    private val repository: ReviewRepository,
    private val clock: Clock,
) {
    // No minute-long learning steps: every interval is at least a day, and fuzzing is off so the
    // same answers always give the same dates.
    private val scheduler = Scheduler.builder()
        .desiredRetention(DESIRED_RETENTION)
        .learningSteps(emptyArray<Duration>())
        .relearningSteps(emptyArray<Duration>())
        .enableFuzzing(false)
        .build()

    suspend operator fun invoke(reviewWord: ReviewWord, remembered: Boolean): Result<Unit> {
        val now = clock.instant()
        val previous = reviewWord.progress
        val rating = if (remembered) Rating.GOOD else Rating.AGAIN
        val card = scheduler.reviewCard(previous.toCard(), rating, now).card()
        val progress = ReviewProgress(
            stability = card.stability,
            difficulty = card.difficulty,
            dueAt = card.due,
            lastReviewedAt = now,
            consecutiveCorrect = if (remembered) (previous?.consecutiveCorrect ?: 0) + 1 else 0,
        )
        return repository.saveProgress(reviewWord.word.text, progress)
    }

    // The card id is unused here; setting it spares the library from generating one.
    private fun ReviewProgress?.toCard(): Card {
        val builder = Card.builder().cardId(0)
        if (this == null) return builder.build()
        return builder
            .state(State.REVIEW)
            .stability(stability)
            .difficulty(difficulty)
            .due(dueAt)
            .lastReview(lastReviewedAt)
            .build()
    }
}
