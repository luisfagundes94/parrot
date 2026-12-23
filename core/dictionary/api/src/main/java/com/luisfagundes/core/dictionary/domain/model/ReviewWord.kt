package com.luisfagundes.core.dictionary.domain.model

/** A saved word and its review progress, which is null until the first review. */
data class ReviewWord(
    val word: Word,
    val progress: ReviewProgress? = null,
)
