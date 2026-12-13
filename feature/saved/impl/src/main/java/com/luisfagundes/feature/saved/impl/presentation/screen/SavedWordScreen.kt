package com.luisfagundes.feature.saved.impl.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luisfagundes.core.common.presentation.arch.compose.CollectUiEffects
import com.luisfagundes.core.designsystem.ui.components.ParrotButton
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.feature.saved.impl.R
import com.luisfagundes.feature.saved.impl.presentation.components.SavedWordList
import com.luisfagundes.feature.saved.impl.presentation.effect.SavedWordEffect
import com.luisfagundes.feature.saved.impl.presentation.event.SavedWordEvent
import com.luisfagundes.feature.saved.impl.presentation.state.SavedWordState
import com.luisfagundes.feature.saved.impl.presentation.viewmodel.SavedWordViewModel
import kotlinx.coroutines.launch

@Composable
internal fun SavedWordScreen(
    onNavigateToWordDetail: (String) -> Unit,
    viewModel: SavedWordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.dispatchEvent(SavedWordEvent.OnLoad)
    }

    CollectUiEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            is SavedWordEffect.NavigateToWordDetail -> onNavigateToWordDetail(effect.word)
            is SavedWordEffect.ShowMessage -> coroutineScope.launch {
                snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    SavedWordScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        sendEvent = viewModel::dispatchEvent
    )
}

@Composable
private fun SavedWordScreen(
    state: SavedWordState,
    snackbarHostState: SnackbarHostState,
    sendEvent: (SavedWordEvent) -> Unit,
) {
    var showDeleteAllDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.saved_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (state is SavedWordState.Content) {
                            Text(
                                text = stringResource(R.string.words, state.words.size),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    if (state is SavedWordState.Content && state.words.isNotEmpty()) {
                        IconButton(onClick = { showDeleteAllDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = stringResource(R.string.delete_all_words)
                            )
                        }
                    }
                },
                modifier = Modifier.padding(vertical = MaterialTheme.spacing.small)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (state) {
            is SavedWordState.Loading -> SavedWordLoading(contentModifier)
            is SavedWordState.Error -> SavedWordError(
                message = state.message,
                onRetryClick = { sendEvent(SavedWordEvent.OnLoad) },
                modifier = contentModifier
            )
            is SavedWordState.Content -> if (state.words.isEmpty()) {
                SavedWordEmpty(contentModifier)
            } else {
                SavedWordList(
                    words = state.words,
                    onWordClick = { sendEvent(SavedWordEvent.OnWordClick(it)) },
                    onDeleteWord = { sendEvent(SavedWordEvent.OnDeleteWord(it)) },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }

    if (showDeleteAllDialog) {
        DeleteAllWordsDialog(
            onConfirm = {
                showDeleteAllDialog = false
                sendEvent(SavedWordEvent.OnDeleteAllWords)
            },
            onDismiss = { showDeleteAllDialog = false }
        )
    }
}

@Composable
private fun DeleteAllWordsDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.delete_all),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        title = { Text(stringResource(R.string.delete_all_words_title)) },
        text = { Text(stringResource(R.string.delete_all_words_message)) }
    )
}

@Composable
private fun SavedWordLoading(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun SavedWordEmpty(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(MaterialTheme.spacing.default),
        verticalArrangement = Arrangement.spacedBy(
            MaterialTheme.spacing.small,
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.no_saved_words),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.no_saved_words_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SavedWordError(
    message: String,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(MaterialTheme.spacing.default),
        verticalArrangement = Arrangement.spacedBy(
            MaterialTheme.spacing.default,
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            textAlign = TextAlign.Center
        )
        ParrotButton(
            text = stringResource(R.string.try_again),
            onClick = onRetryClick
        )
    }
}

@Composable
@PreviewLightDark
private fun SavedWordScreenPreview() {
    ParrotTheme {
        Surface(Modifier.fillMaxSize()) {
            SavedWordScreen(
                state = SavedWordState.Content(
                    listOf(
                        SavedWord("serendipity", "noun", "A happy discovery made by chance."),
                        SavedWord("resilient", "adjective", "Able to recover quickly.")
                    )
                ),
                snackbarHostState = remember { SnackbarHostState() },
                sendEvent = {}
            )
        }
    }
}

@Composable
@PreviewLightDark
private fun SavedWordEmptyPreview() {
    ParrotTheme {
        Surface(Modifier.fillMaxSize()) {
            SavedWordScreen(
                state = SavedWordState.Content(),
                snackbarHostState = remember { SnackbarHostState() },
                sendEvent = {}
            )
        }
    }
}
