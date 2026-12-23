package com.luisfagundes.feature.review.impl.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luisfagundes.core.common.presentation.arch.compose.CollectUiEffects
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.feature.review.impl.R
import com.luisfagundes.feature.review.impl.domain.model.RecallPrompt
import com.luisfagundes.feature.review.impl.domain.model.ReviewStage
import com.luisfagundes.feature.review.impl.presentation.components.ReviewMessage
import com.luisfagundes.feature.review.impl.presentation.components.ReviewQuestion
import com.luisfagundes.feature.review.impl.presentation.components.ReviewSummary
import com.luisfagundes.feature.review.impl.presentation.effect.ReviewSessionEffect
import com.luisfagundes.feature.review.impl.presentation.event.ReviewSessionEvent
import com.luisfagundes.feature.review.impl.presentation.state.ReviewCard
import com.luisfagundes.feature.review.impl.presentation.state.ReviewSessionState
import com.luisfagundes.feature.review.impl.presentation.viewmodel.ReviewSessionViewModel
import kotlinx.coroutines.launch

@Composable
internal fun ReviewSessionScreen(
    onNavigateBack: () -> Unit,
    onNavigateToWordDetail: (String) -> Unit,
    viewModel: ReviewSessionViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.dispatchEvent(ReviewSessionEvent.OnLoad)
    }

    CollectUiEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            ReviewSessionEffect.NavigateBack -> onNavigateBack()
            is ReviewSessionEffect.NavigateToWordDetail -> onNavigateToWordDetail(effect.word)
            is ReviewSessionEffect.ShowMessage -> coroutineScope.launch {
                snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    ReviewSessionScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        sendEvent = viewModel::dispatchEvent
    )
}

@Composable
private fun ReviewSessionScreen(
    state: ReviewSessionState,
    snackbarHostState: SnackbarHostState,
    sendEvent: (ReviewSessionEvent) -> Unit,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            SessionHeader(
                question = state as? ReviewSessionState.Question,
                onCloseClick = { sendEvent(ReviewSessionEvent.OnCloseClick) }
            )
            val modifier = Modifier.fillMaxSize()
            when (state) {
                ReviewSessionState.Loading -> Box(modifier, contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is ReviewSessionState.Error -> ReviewMessage(
                    title = state.message,
                    actionLabel = stringResource(R.string.try_again),
                    onActionClick = { sendEvent(ReviewSessionEvent.OnLoad) },
                    modifier = modifier
                )
                is ReviewSessionState.Question -> ReviewQuestion(state.card, sendEvent, modifier)
                is ReviewSessionState.Summary -> ReviewSummary(state, sendEvent, modifier)
            }
        }
    }
}

@Composable
private fun SessionHeader(
    question: ReviewSessionState.Question?,
    onCloseClick: () -> Unit,
) {
    Row(
        modifier = Modifier.padding(MaterialTheme.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onCloseClick) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.close_review)
            )
        }
        question?.let {
            val description = stringResource(R.string.session_progress, it.completed, it.total)
            LinearProgressIndicator(
                progress = { it.completed / it.total.toFloat() },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = MaterialTheme.spacing.default)
                    .semantics { contentDescription = description }
            )
        }
    }
}

@Composable
@PreviewLightDark
private fun ReviewSessionScreenPreview() {
    ParrotTheme {
        Surface(Modifier.fillMaxSize()) {
            ReviewSessionScreen(
                state = ReviewSessionState.Question(
                    card = ReviewCard(
                        turn = 1,
                        word = "resilient",
                        partOfSpeech = "adjective",
                        definition = "Able to recover quickly.",
                        example = "She is very resilient.",
                        stage = ReviewStage.RECALL,
                        prompt = RecallPrompt(
                            definition = "Able to recover quickly.",
                            sentence = "She is very _______.",
                            acceptedAnswers = setOf("resilient")
                        )
                    ),
                    completed = 2,
                    total = 8
                ),
                snackbarHostState = remember { SnackbarHostState() },
                sendEvent = {}
            )
        }
    }
}
