package com.luisfagundes.feature.word.impl.presentation.viewmodel

import app.cash.turbine.test
import com.luisfagundes.feature.word.api.navigation.WordReminderSettingsKey
import com.luisfagundes.feature.word.impl.presentation.effect.WordReminderSettingsEffect
import com.luisfagundes.feature.word.impl.presentation.event.WordReminderSettingsEvent
import com.luisfagundes.feature.word.impl.tools.MainDispatcherExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

internal class WordReminderSettingsViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcher = MainDispatcherExtension()

    private val viewModel = WordReminderSettingsViewModel(
        WordReminderSettingsKey("serendipity", "First definition.")
    )

    @Test
    fun `OnBackClick navigates back`() = runTest {
        viewModel.uiEffect.test {
            // When
            viewModel.dispatchEvent(WordReminderSettingsEvent.OnBackClick)

            // Then
            assertEquals(WordReminderSettingsEffect.NavigateBack, awaitItem())
        }
    }
}
