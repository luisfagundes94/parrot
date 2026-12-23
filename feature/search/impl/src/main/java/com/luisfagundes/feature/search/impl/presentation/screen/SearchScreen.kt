package com.luisfagundes.feature.search.impl.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luisfagundes.core.common.presentation.arch.compose.CollectUiEffects
import com.luisfagundes.core.designsystem.ui.components.ParrotButton
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.core.dictionary.domain.model.Word
import com.luisfagundes.feature.search.impl.R
import com.luisfagundes.feature.search.impl.presentation.components.PrivacyPolicyLink
import com.luisfagundes.feature.search.impl.presentation.components.RecentlyLookedUpWords
import com.luisfagundes.feature.search.impl.presentation.components.WordSearchBar
import com.luisfagundes.feature.search.impl.presentation.effect.SearchEffect
import com.luisfagundes.feature.search.impl.presentation.event.SearchEvent
import com.luisfagundes.feature.search.impl.presentation.state.SearchState
import com.luisfagundes.feature.search.impl.presentation.viewmodel.SearchViewModel

@Composable
internal fun SearchScreen(
    onNavigateToWordDetail: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.dispatchEvent(SearchEvent.OnGetRecentlyLookedUpWords)
    }

    CollectUiEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            is SearchEffect.NavigateToWordDetail -> onNavigateToWordDetail(effect.word)
        }
    }

    SearchScreen(
        state = state,
        sendEvent = viewModel::dispatchEvent
    )
}

@Composable
private fun SearchScreen(
    state: SearchState,
    sendEvent: (SearchEvent) -> Unit,
) {
    when (state) {
        is SearchState.Error -> SearchErrorContent(
            message = state.message,
            sendEvent = sendEvent,
            modifier = Modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacing.default)
        )
        is SearchState.Content -> SearchContent(
            suggestions = state.suggestions,
            recentlyLookedUpWords = state.recentlyLookedUpWords,
            sendEvent = sendEvent,
            modifier = Modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacing.default)
        )
    }
}

@Composable
private fun SearchErrorContent(
    message: String,
    sendEvent: (SearchEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(
            modifier = Modifier.height(MaterialTheme.spacing.default)
        )
        ParrotButton(
            text = stringResource(R.string.try_again),
            onClick = { sendEvent(SearchEvent.OnGetRecentlyLookedUpWords) }
        )
    }
}

@Composable
private fun SearchContent(
    suggestions: List<String>,
    recentlyLookedUpWords: List<Word>,
    sendEvent: (SearchEvent) -> Unit,
    modifier: Modifier
) {
    Column(
        modifier = modifier
    ) {
        WordSearchBar(
            suggestions = suggestions,
            onQueryChange = { sendEvent(SearchEvent.OnQueryChange(it)) },
            onSearch = { sendEvent(SearchEvent.OnSearchClick(it)) },
            modifier = Modifier.fillMaxWidth()
        )
        if (recentlyLookedUpWords.isNotEmpty()) {
            RecentlyLookedUpWords(
                words = recentlyLookedUpWords,
                onWordClick = { sendEvent(SearchEvent.OnWordClick(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = MaterialTheme.spacing.default)
            )
        } else {
            Spacer(
                modifier = Modifier.weight(1f)
            )
        }
        PrivacyPolicyLink(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
@PreviewLightDark
private fun SearchScreenContentPreview() {
    ParrotTheme {
        Surface(Modifier.fillMaxSize()) {
            SearchScreen(
                state = SearchState.Content(),
                sendEvent = {}
            )
        }
    }
}

@Composable
@PreviewLightDark
private fun SearchScreenErrorContentPreview() {
    ParrotTheme {
        Surface(Modifier.fillMaxSize()) {
            SearchScreen(
                state = SearchState.Error("ops, something went wrong"),
                sendEvent = {}
            )
        }
    }
}
