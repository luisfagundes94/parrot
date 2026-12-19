package com.luisfagundes.feature.word.impl.di

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.luisfagundes.core.navigation.EntryProviderInstaller
import com.luisfagundes.feature.word.api.navigation.WordDetailNavKey
import com.luisfagundes.feature.word.api.navigation.WordReminderSettingsKey
import com.luisfagundes.feature.word.impl.presentation.screen.WordDetailScreen
import com.luisfagundes.feature.word.impl.presentation.screen.WordReminderSettingsScreen
import com.luisfagundes.feature.word.impl.presentation.viewmodel.WordReminderSettingsViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal object WordNavModule {
    @Provides
    @IntoSet
    fun installer(): EntryProviderInstaller = { navigator ->
        entry<WordDetailNavKey> { key ->
            WordDetailScreen(
                word = key.word,
                onNavigateBack = navigator::goBack,
                onNavigateToReminderSettings = { word, partOfSpeech, description ->
                    navigator.navigate(WordReminderSettingsKey(word, partOfSpeech, description))
                }
            )
        }
        entry<WordReminderSettingsKey> { key ->
            val viewModel =
                hiltViewModel<WordReminderSettingsViewModel, WordReminderSettingsViewModel.Factory>(
                    creationCallback = { factory -> factory.create(key) }
                )
            WordReminderSettingsScreen(
                viewModel = viewModel,
                onNavigateBack = navigator::goBack,
                onReminderSaved = navigator::goToRoot
            )
        }
    }
}
