package com.luisfagundes.feature.saved.impl.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.luisfagundes.core.common.presentation.arch.viewmodel.ViewModel
import com.luisfagundes.core.common.tools.ResourceProvider
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import com.luisfagundes.feature.saved.impl.R
import com.luisfagundes.feature.saved.impl.presentation.effect.SavedWordEffect
import com.luisfagundes.feature.saved.impl.presentation.event.SavedWordEvent
import com.luisfagundes.feature.saved.impl.presentation.state.SavedWordState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@HiltViewModel
internal class SavedWordViewModel @Inject constructor(
    private val repository: SavedWordRepository,
    private val resourceProvider: ResourceProvider
) : ViewModel<SavedWordState, SavedWordEvent, SavedWordEffect>(
    initialState = SavedWordState.Loading
) {
    private var observeJob: Job? = null

    override fun dispatchEvent(event: SavedWordEvent) {
        when (event) {
            is SavedWordEvent.OnLoad -> observeSavedWords()
            is SavedWordEvent.OnWordClick -> sendEffect {
                SavedWordEffect.NavigateToWordDetail(event.word)
            }
            is SavedWordEvent.OnDeleteWord -> deleteWord(event.word)
            is SavedWordEvent.OnDeleteAllWords -> deleteAllWords()
        }
    }

    // The screen re-sends OnLoad whenever it is shown again; keep a single live collection.
    // A collection that failed has completed, so OnLoad doubles as the retry.
    private fun observeSavedWords() {
        if (observeJob?.isActive == true) return
        setState { SavedWordState.Loading }
        observeJob = viewModelScope.launch {
            repository.observeSavedWords()
                .catch {
                    val message = resourceProvider.getString(R.string.something_went_wrong)
                    setState { SavedWordState.Error(message) }
                }
                .collect { words -> setState { SavedWordState.Content(words) } }
        }
    }

    private fun deleteAllWords() {
        viewModelScope.launch {
            repository.removeAll().onFailure {
                val message = resourceProvider.getString(R.string.could_not_delete_all_words)
                sendEffect { SavedWordEffect.ShowMessage(message) }
            }
        }
    }

    private fun deleteWord(word: String) {
        viewModelScope.launch {
            repository.remove(word).onFailure {
                val message = resourceProvider.getString(R.string.could_not_delete_word, word)
                sendEffect { SavedWordEffect.ShowMessage(message) }
            }
        }
    }
}
