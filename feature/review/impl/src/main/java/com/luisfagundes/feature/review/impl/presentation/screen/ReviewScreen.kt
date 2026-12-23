package com.luisfagundes.feature.review.impl.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luisfagundes.core.common.presentation.arch.compose.CollectUiEffects
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.feature.review.impl.R
import com.luisfagundes.feature.review.impl.presentation.components.ReviewMessage
import com.luisfagundes.feature.review.impl.presentation.effect.ReviewEffect
import com.luisfagundes.feature.review.impl.presentation.event.ReviewEvent
import com.luisfagundes.feature.review.impl.presentation.state.ReviewState
import com.luisfagundes.feature.review.impl.presentation.viewmodel.ReviewViewModel

@Composable
internal fun ReviewScreen(
    onNavigateToSession: () -> Unit,
    onNavigateToSearch: () -> Unit,
    viewModel: ReviewViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.dispatchEvent(ReviewEvent.OnLoad)
    }

    CollectUiEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            ReviewEffect.NavigateToSession -> onNavigateToSession()
            ReviewEffect.NavigateToSearch -> onNavigateToSearch()
        }
    }

    ReviewScreen(state = state, sendEvent = viewModel::dispatchEvent)
}

@Composable
private fun ReviewScreen(
    state: ReviewState,
    sendEvent: (ReviewEvent) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.review_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.padding(vertical = MaterialTheme.spacing.small)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (state) {
            ReviewState.Loading -> Box(modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is ReviewState.Error -> ReviewMessage(
                title = state.message,
                actionLabel = stringResource(R.string.try_again),
                onActionClick = { sendEvent(ReviewEvent.OnLoad) },
                modifier = modifier
            )
            ReviewState.NoSavedWords -> ReviewMessage(
                title = stringResource(R.string.nothing_to_review),
                description = stringResource(R.string.nothing_to_review_hint),
                actionLabel = stringResource(R.string.search_a_word),
                onActionClick = { sendEvent(ReviewEvent.OnSearchClick) },
                modifier = modifier
            )
            is ReviewState.Ready -> {
                val count = state.newCount + state.reviewCount
                ReviewMessage(
                    title = pluralStringResource(R.plurals.words_to_review, count, count),
                    description = stringResource(
                        R.string.new_and_review_count,
                        state.newCount,
                        state.reviewCount
                    ),
                    actionLabel = stringResource(R.string.start_review),
                    onActionClick = { sendEvent(ReviewEvent.OnStartClick) },
                    modifier = modifier
                )
            }
            is ReviewState.CaughtUp -> ReviewMessage(
                title = stringResource(R.string.all_done),
                description = pluralStringResource(
                    R.plurals.next_review_in_days,
                    state.daysUntilNextReview,
                    state.daysUntilNextReview
                ),
                modifier = modifier
            )
        }
    }
}

@Composable
@PreviewLightDark
private fun ReviewScreenPreview() {
    ParrotTheme {
        Surface(Modifier.fillMaxSize()) {
            ReviewScreen(
                state = ReviewState.Ready(newCount = 3, reviewCount = 5),
                sendEvent = {}
            )
        }
    }
}
