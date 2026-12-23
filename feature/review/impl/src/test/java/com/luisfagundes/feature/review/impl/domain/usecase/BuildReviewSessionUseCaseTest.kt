package com.luisfagundes.feature.review.impl.domain.usecase

import com.luisfagundes.feature.review.impl.tools.fixedClock
import com.luisfagundes.feature.review.impl.tools.now
import com.luisfagundes.feature.review.impl.tools.reviewWord
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class BuildReviewSessionUseCaseTest {

    private val buildSession = BuildReviewSessionUseCase(fixedClock)

    @Test
    fun `puts the most overdue words first and new words last, oldest saved first`() {
        // Given
        val words = listOf(
            reviewWord("newest"),
            reviewWord("recent", dueIn = Duration.ofDays(-1)),
            reviewWord("oldest"),
            reviewWord("overdue", dueIn = Duration.ofDays(-5)),
        )

        // When
        val queue = buildSession(words)

        // Then
        assertEquals(listOf("overdue", "recent", "oldest", "newest"), queue.words.map { it.word.text })
    }

    @Test
    fun `counts a word due later today but not one due tomorrow`() {
        // Given
        val words = listOf(
            reviewWord("tonight", dueIn = Duration.ofHours(11)),
            reviewWord("tomorrow", dueIn = Duration.ofHours(12)),
        )

        // When
        val queue = buildSession(words)

        // Then
        assertEquals(listOf("tonight"), queue.words.map { it.word.text })
        assertEquals(now + Duration.ofHours(12), queue.nextDueAt)
    }

    @Test
    fun `limits new words`() {
        // When
        val queue = buildSession(List(8) { reviewWord("new$it") })

        // Then
        assertEquals(MAX_NEW_WORDS, queue.words.size)
    }

    @Test
    fun `limits the session size and leaves no room for new words when enough are due`() {
        // Given
        val due = List(12) { reviewWord("due$it", dueIn = Duration.ofDays(-1)) }

        // When
        val queue = buildSession(due + reviewWord("new"))

        // Then
        assertEquals(SESSION_SIZE, queue.words.size)
        assertEquals(0, queue.words.count { it.progress == null })
    }
}
