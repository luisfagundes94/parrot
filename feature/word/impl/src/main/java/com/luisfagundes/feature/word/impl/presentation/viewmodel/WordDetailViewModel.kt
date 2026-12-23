package com.luisfagundes.feature.word.impl.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.luisfagundes.core.common.presentation.arch.viewmodel.ViewModel
import com.luisfagundes.core.common.speech.WordSpeaker
import com.luisfagundes.core.common.tools.ResourceProvider
import com.luisfagundes.core.dictionary.domain.model.Meaning
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.core.dictionary.domain.model.WordEntry
import com.luisfagundes.core.dictionary.domain.model.WordNotFoundException
import com.luisfagundes.core.dictionary.domain.repository.DictionaryRepository
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import com.luisfagundes.feature.reminder.api.schedule.ReminderScheduler
import com.luisfagundes.feature.word.impl.R
import com.luisfagundes.feature.word.impl.presentation.effect.WordDetailEffect
import com.luisfagundes.feature.word.impl.presentation.event.WordDetailEvent
import com.luisfagundes.feature.word.impl.presentation.state.MeaningUi
import com.luisfagundes.feature.word.impl.presentation.state.WordDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@HiltViewModel
internal class WordDetailViewModel @Inject constructor(
    private val repository: DictionaryRepository,
    private val savedWordRepository: SavedWordRepository,
    private val wordSpeaker: WordSpeaker,
    private val reminderScheduler: ReminderScheduler,
    private val resourceProvider: ResourceProvider
) : ViewModel<WordDetailState, WordDetailEvent, WordDetailEffect>(
    initialState = WordDetailState.Loading
) {
    private var requestedWord: String? = null
    private var loadJob: Job? = null
    private var bookmarkJob: Job? = null
    private var playbackJob: Job? = null

    override fun dispatchEvent(event: WordDetailEvent) {
        when (event) {
            is WordDetailEvent.OnLoad -> load(event.word)
            is WordDetailEvent.OnBookmarkClick -> toggleBookmark()
            is WordDetailEvent.OnPlayAudioClick -> togglePlayback()
            is WordDetailEvent.OnSetReminderClick -> openReminderSettings()
            is WordDetailEvent.OnBackClick -> sendEffect {
                WordDetailEffect.NavigateBack
            }
        }
    }

    private fun load(word: String) {
        // The screen re-sends OnLoad after configuration changes; keep what we already have.
        if (requestedWord == word && getCurrentState() !is WordDetailState.Error) return
        requestedWord = word

        playbackJob?.cancel()
        loadJob?.cancel()
        bookmarkJob?.cancel()
        setState { WordDetailState.Loading }
        loadJob = viewModelScope.launch {
            repository.search(word)
                .onSuccess { entries ->
                    if (entries.isEmpty()) {
                        setState { WordDetailState.Error(notFoundMessage(word)) }
                    } else {
                        val content = entries.toContent()
                        setState { content }
                        observeSavedWord(content.word)
                    }
                }
                .onFailure { error ->
                    val message = if (error is WordNotFoundException) {
                        notFoundMessage(word)
                    } else {
                        resourceProvider.getString(R.string.something_went_wrong)
                    }
                    setState { WordDetailState.Error(message) }
                }
        }
    }

    override fun onCleared() {
        wordSpeaker.release()
        super.onCleared()
    }

    private fun notFoundMessage(word: String) =
        resourceProvider.getString(R.string.no_definition_found, word)

    // The saved collection is the source of truth: the flag follows it, including removals made
    // from the saved screen.
    private fun observeSavedWord(word: String) {
        bookmarkJob?.cancel()
        bookmarkJob = viewModelScope.launch {
            savedWordRepository.observeSavedWord(word)
                .catch { /* The word stays readable; the bookmark just keeps its last known value. */ }
                .collect { saved ->
                    setStateOf<WordDetailState.Content> {
                        it.copy(
                            isBookmarked = saved != null,
                            reminder = saved?.reminder
                        )
                    }
                }
        }
    }

    private fun toggleBookmark() {
        val content = getCurrentState() as? WordDetailState.Content ?: return
        viewModelScope.launch {
            // A failed write leaves the collection untouched, so the observed flag stays truthful.
            if (content.isBookmarked) {
                savedWordRepository.remove(content.word)
                    .onSuccess { reminderScheduler.cancel(content.word) }
            } else {
                savedWordRepository.save(content.toSavedWord())
            }
        }
    }

    private fun openReminderSettings() {
        val content = getCurrentState() as? WordDetailState.Content ?: return
        val meaning = content.meanings.firstOrNull() ?: return
        sendEffect {
            WordDetailEffect.NavigateToReminderSettings(
                word = content.word,
                partOfSpeech = meaning.partOfSpeech,
                description = meaning.definition
            )
        }
    }

    private fun togglePlayback() {
        val content = getCurrentState() as? WordDetailState.Content ?: return
        if (playbackJob?.isActive == true) {
            playbackJob?.cancel()
            return
        }
        playbackJob = viewModelScope.launch {
            setStateOf<WordDetailState.Content> { it.copy(isPlayingAudio = true) }
            try {
                // A failed playback only resets the speaker; the word stays readable.
                wordSpeaker.speak(content.word)
            } finally {
                setStateOf<WordDetailState.Content> { it.copy(isPlayingAudio = false) }
            }
        }
    }

    private fun navigateBack() {
        sendEffect { WordDetailEffect.NavigateBack }
    }

    private fun WordDetailState.Content.toSavedWord(): SavedWord {
        val meaning = meanings.firstOrNull()
        return SavedWord(
            text = word,
            partOfSpeech = meaning?.partOfSpeech.orEmpty(),
            definition = meaning?.definition.orEmpty(),
            example = meaning?.definitionExample,
        )
    }

    private fun List<WordEntry>.toContent() = WordDetailState.Content(
        word = first().word,
        phonetic = firstNotNullOfOrNull { it.phonetic },
        meanings = flatMap { it.meanings }.mapNotNull { it.toUi() },
    )

    private fun Meaning.toUi(): MeaningUi? {
        val definition = definitions.firstOrNull { it.text.isNotBlank() } ?: return null
        return MeaningUi(
            partOfSpeech = partOfSpeech,
            definition = definition.text,
            examples = definitions
                .mapNotNull { it.example?.takeIf(String::isNotBlank) }
                .distinct(),
            definitionExample = definition.example?.takeIf(String::isNotBlank),
        )
    }
}
