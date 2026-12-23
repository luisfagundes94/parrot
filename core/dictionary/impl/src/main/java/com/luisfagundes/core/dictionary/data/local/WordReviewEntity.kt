package com.luisfagundes.core.dictionary.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.luisfagundes.core.dictionary.domain.model.ReviewProgress
import com.luisfagundes.core.dictionary.domain.model.ReviewWord
import java.time.Instant

@Entity(
    tableName = "word_reviews",
    foreignKeys = [
        ForeignKey(
            entity = SavedWordEntity::class,
            parentColumns = ["word"],
            childColumns = ["word"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class WordReviewEntity(
    @PrimaryKey val word: String,
    val stability: Double,
    val difficulty: Double,
    val dueAtMillis: Long,
    val lastReviewedAtMillis: Long,
    val consecutiveCorrect: Int,
)

internal data class SavedWordWithReview(
    @Embedded val savedWord: SavedWordEntity,
    @Relation(parentColumn = "word", entityColumn = "word") val review: WordReviewEntity?,
)

internal fun SavedWordWithReview.toDomain() = ReviewWord(
    word = savedWord.toDomain(),
    progress = review?.toDomain(),
)

private fun WordReviewEntity.toDomain() = ReviewProgress(
    stability = stability,
    difficulty = difficulty,
    dueAt = Instant.ofEpochMilli(dueAtMillis),
    lastReviewedAt = Instant.ofEpochMilli(lastReviewedAtMillis),
    consecutiveCorrect = consecutiveCorrect,
)
