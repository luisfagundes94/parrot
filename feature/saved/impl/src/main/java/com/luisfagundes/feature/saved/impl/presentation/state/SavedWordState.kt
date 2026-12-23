package com.luisfagundes.feature.saved.impl.presentation.state

import com.luisfagundes.core.common.presentation.arch.state.UiState
import com.luisfagundes.core.dictionary.domain.model.Word

internal sealed interface SavedWordState : UiState {
    data object Loading : SavedWordState

    data class Error(val message: String) : SavedWordState

    /** An empty [words] list is the empty state. */
    data class Content(val words: List<Word> = emptyList()) : SavedWordState
}
