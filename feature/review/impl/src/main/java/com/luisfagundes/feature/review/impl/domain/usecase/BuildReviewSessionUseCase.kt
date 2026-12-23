package com.luisfagundes.feature.review.impl.domain.usecase

import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import com.luisfagundes.feature.review.impl.domain.model.ReviewQueue
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

internal const val SESSION_SIZE = 10
internal const val MAX_NEW_WORDS = 5

internal class BuildReviewSessionUseCase @Inject constructor(
    private val clock: Clock,
) {
    /** [words] come most recently saved first, so new ones are introduced in the order saved. */
    operator fun invoke(words: List<ReviewWord>): ReviewQueue {
        val endOfToday = LocalDate.now(clock).plusDays(1).atStartOfDay(clock.zone).toInstant()
        val (new, reviewed) = words.partition { it.progress == null }
        val (due, later) = reviewed.partition { checkNotNull(it.progress).dueAt < endOfToday }

        val overdueFirst = due.sortedBy { it.progress?.dueAt }.take(SESSION_SIZE)
        val newWords = new.asReversed().take(minOf(MAX_NEW_WORDS, SESSION_SIZE - overdueFirst.size))

        return ReviewQueue(
            words = overdueFirst + newWords,
            nextDueAt = later.mapNotNull { it.progress?.dueAt }.minOrNull(),
        )
    }
}
