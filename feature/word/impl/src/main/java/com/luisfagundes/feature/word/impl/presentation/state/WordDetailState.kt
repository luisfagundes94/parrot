package com.luisfagundes.feature.word.impl.presentation.state

import com.luisfagundes.core.common.presentation.arch.state.UiState
import com.luisfagundes.core.dictionary.domain.model.Reminder

internal sealed interface WordDetailState : UiState {
    data object Loading : WordDetailState

    data class Error(val message: String) : WordDetailState

    data class Content(
        val word: String,
        val phonetic: String?,
        val meanings: List<MeaningUi>,
        val isBookmarked: Boolean = false,
        val isPlayingAudio: Boolean = false,
        val reminder: Reminder? = null,
    ) : WordDetailState
}

internal data class MeaningUi(
    val partOfSpeech: String,
    val definition: String,
    val examples: List<String>,
    val definitionExample: String? = null,
)
