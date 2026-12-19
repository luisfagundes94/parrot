package com.luisfagundes.feature.reminder.impl.di

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.luisfagundes.core.navigation.EntryProviderInstaller
import com.luisfagundes.feature.reminder.api.navigation.ReminderSettingsNavKey
import com.luisfagundes.feature.reminder.api.navigation.RemindersNavKey
import com.luisfagundes.feature.reminder.impl.presentation.screen.RemindersScreen
import com.luisfagundes.feature.reminder.impl.presentation.screen.WordReminderSettingsScreen
import com.luisfagundes.feature.reminder.impl.presentation.viewmodel.WordReminderSettingsViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal object ReminderNavModule {
    @Provides
    @IntoSet
    fun installer(): EntryProviderInstaller = { navigator ->
        entry<RemindersNavKey> {
            RemindersScreen(
                onNavigateToReminderSettings = { word, partOfSpeech, description ->
                    navigator.navigate(ReminderSettingsNavKey(word, partOfSpeech, description))
                }
            )
        }
        entry<ReminderSettingsNavKey> { key ->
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
