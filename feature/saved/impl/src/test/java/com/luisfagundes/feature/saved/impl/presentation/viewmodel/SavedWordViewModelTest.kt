package com.luisfagundes.feature.saved.impl.presentation.viewmodel

import app.cash.turbine.test
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.feature.saved.impl.presentation.effect.SavedWordEffect
import com.luisfagundes.feature.saved.impl.presentation.event.SavedWordEvent
import com.luisfagundes.feature.saved.impl.presentation.state.SavedWordState
import com.luisfagundes.feature.saved.impl.tools.FakeResourceProvider
import com.luisfagundes.feature.saved.impl.tools.FakeSavedWordRepository
import com.luisfagundes.feature.saved.impl.tools.MainDispatcherExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

internal class SavedWordViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    private val repository = FakeSavedWordRepository()
    private val viewModel = SavedWordViewModel(repository, FakeResourceProvider())

    private val serendipity = SavedWord("serendipity", "noun", "A happy accident.")
    private val resilient = SavedWord("resilient", "adjective", "Able to recover.")

    @Test
    fun `starts in loading state`() {
        assertEquals(SavedWordState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `OnLoad shows the saved words`() {
        // Given
        repository.words.value = listOf(serendipity, resilient)

        // When
        viewModel.dispatchEvent(SavedWordEvent.OnLoad)

        // Then
        assertEquals(SavedWordState.Content(listOf(serendipity, resilient)), viewModel.uiState.value)
    }

    @Test
    fun `OnLoad shows empty content when nothing is saved`() {
        // When
        viewModel.dispatchEvent(SavedWordEvent.OnLoad)

        // Then
        assertEquals(SavedWordState.Content(emptyList()), viewModel.uiState.value)
    }

    @Test
    fun `content follows later changes to the saved words`() {
        // Given
        viewModel.dispatchEvent(SavedWordEvent.OnLoad)

        // When
        repository.words.value = listOf(serendipity)

        // Then
        assertEquals(SavedWordState.Content(listOf(serendipity)), viewModel.uiState.value)
    }

    @Test
    fun `OnLoad shows an error when observing fails and recovers on retry`() {
        // Given
        repository.observeFailure = IllegalStateException("db closed")
        viewModel.dispatchEvent(SavedWordEvent.OnLoad)
        assertInstanceOf(SavedWordState.Error::class.java, viewModel.uiState.value)

        // When the user retries and the database works again
        repository.observeFailure = null
        repository.words.value = listOf(serendipity)
        viewModel.dispatchEvent(SavedWordEvent.OnLoad)

        // Then
        assertEquals(SavedWordState.Content(listOf(serendipity)), viewModel.uiState.value)
    }

    @Test
    fun `OnDeleteWord removes the word from the list`() {
        // Given
        repository.words.value = listOf(serendipity, resilient)
        viewModel.dispatchEvent(SavedWordEvent.OnLoad)

        // When
        viewModel.dispatchEvent(SavedWordEvent.OnDeleteWord("serendipity"))

        // Then
        assertEquals(SavedWordState.Content(listOf(resilient)), viewModel.uiState.value)
    }

    @Test
    fun `OnDeleteWord reports a message when deleting fails`() = runTest {
        // Given
        repository.words.value = listOf(serendipity)
        viewModel.dispatchEvent(SavedWordEvent.OnLoad)
        repository.failure = IllegalStateException("disk full")

        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(SavedWordEvent.OnDeleteWord("serendipity"))

            // Then
            assertInstanceOf(SavedWordEffect.ShowMessage::class.java, awaitItem())
        }
        assertEquals(SavedWordState.Content(listOf(serendipity)), viewModel.uiState.value)
    }

    @Test
    fun `OnDeleteAllWords empties the list`() {
        // Given
        repository.words.value = listOf(serendipity, resilient)
        viewModel.dispatchEvent(SavedWordEvent.OnLoad)

        // When
        viewModel.dispatchEvent(SavedWordEvent.OnDeleteAllWords)

        // Then
        assertEquals(SavedWordState.Content(emptyList()), viewModel.uiState.value)
    }

    @Test
    fun `OnDeleteAllWords reports a message when deleting fails`() = runTest {
        // Given
        repository.words.value = listOf(serendipity)
        viewModel.dispatchEvent(SavedWordEvent.OnLoad)
        repository.failure = IllegalStateException("disk full")

        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(SavedWordEvent.OnDeleteAllWords)

            // Then
            assertInstanceOf(SavedWordEffect.ShowMessage::class.java, awaitItem())
        }
        assertEquals(SavedWordState.Content(listOf(serendipity)), viewModel.uiState.value)
    }

    @Test
    fun `OnWordClick navigates to the word detail`() = runTest {
        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(SavedWordEvent.OnWordClick("serendipity"))

            // Then
            assertEquals(SavedWordEffect.NavigateToWordDetail("serendipity"), awaitItem())
        }
    }
}
