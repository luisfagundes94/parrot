package com.luisfagundes.feature.review.impl.di

import com.luisfagundes.core.navigation.EntryProviderInstaller
import com.luisfagundes.feature.review.api.navigation.ReviewNavKey
import com.luisfagundes.feature.review.api.navigation.ReviewSessionNavKey
import com.luisfagundes.feature.review.impl.presentation.screen.ReviewScreen
import com.luisfagundes.feature.review.impl.presentation.screen.ReviewSessionScreen
import com.luisfagundes.feature.search.api.navigation.SearchNavKey
import com.luisfagundes.feature.word.api.navigation.WordDetailNavKey
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal object ReviewNavModule {
    @Provides
    @IntoSet
    fun installer(): EntryProviderInstaller = { navigator ->
        entry<ReviewNavKey> {
            ReviewScreen(
                onNavigateToSession = { navigator.navigate(ReviewSessionNavKey) },
                onNavigateToSearch = { navigator.navigate(SearchNavKey) },
            )
        }
        entry<ReviewSessionNavKey> {
            ReviewSessionScreen(
                onNavigateBack = navigator::goBack,
                onNavigateToWordDetail = { word -> navigator.navigate(WordDetailNavKey(word)) },
            )
        }
    }
}
