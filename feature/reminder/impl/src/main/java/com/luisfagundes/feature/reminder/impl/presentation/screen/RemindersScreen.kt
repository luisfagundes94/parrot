package com.luisfagundes.feature.reminder.impl.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.pluralStringResource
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
import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.feature.reminder.impl.R
import com.luisfagundes.feature.reminder.impl.presentation.components.WordReminderCard
import com.luisfagundes.feature.reminder.impl.presentation.effect.RemindersEffect
import com.luisfagundes.feature.reminder.impl.presentation.event.RemindersEvent
import com.luisfagundes.feature.reminder.impl.presentation.state.RemindersState
import com.luisfagundes.feature.reminder.impl.presentation.state.WordReminderUi
import com.luisfagundes.feature.reminder.impl.presentation.viewmodel.RemindersViewModel
import java.time.LocalTime
import kotlinx.coroutines.launch

@Composable
internal fun RemindersScreen(
    onNavigateToReminderSettings: (word: String, partOfSpeech: String, description: String) -> Unit,
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.dispatchEvent(RemindersEvent.OnLoad)
    }

    CollectUiEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            is RemindersEffect.NavigateToReminderSettings -> onNavigateToReminderSettings(
                effect.word,
                effect.partOfSpeech,
                effect.description
            )
            is RemindersEffect.ShowMessage -> coroutineScope.launch {
                snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    RemindersScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        sendEvent = viewModel::dispatchEvent
    )
}

@Composable
private fun RemindersScreen(
    state: RemindersState,
    snackbarHostState: SnackbarHostState,
    sendEvent: (RemindersEvent) -> Unit,
) {
    var showDeleteAllDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.reminders_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (state is RemindersState.Content) {
                            Text(
                                text = pluralStringResource(
                                    R.plurals.reminders_count,
                                    state.reminders.size,
                                    state.reminders.size
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    if (state is RemindersState.Content && state.reminders.isNotEmpty()) {
                        IconButton(onClick = { showDeleteAllDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = stringResource(R.string.delete_all_reminders)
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
            is RemindersState.Loading -> RemindersLoading(contentModifier)
            is RemindersState.Error -> RemindersError(
                message = state.message,
                onRetryClick = { sendEvent(RemindersEvent.OnLoad) },
                modifier = contentModifier
            )
            is RemindersState.Content -> if (state.reminders.isEmpty()) {
                RemindersEmpty(contentModifier)
            } else {
                RemindersList(
                    reminders = state.reminders,
                    sendEvent = sendEvent,
                    modifier = contentModifier
                )
            }
        }
    }

    if (showDeleteAllDialog) {
        DeleteAllRemindersDialog(
            onConfirm = {
                showDeleteAllDialog = false
                sendEvent(RemindersEvent.OnDeleteAllReminders)
            },
            onDismiss = { showDeleteAllDialog = false }
        )
    }
}

@Composable
private fun RemindersList(
    reminders: List<WordReminderUi>,
    sendEvent: (RemindersEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(MaterialTheme.spacing.default),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.default)
    ) {
        items(items = reminders, key = { it.word }) { reminder ->
            WordReminderCard(
                reminder = reminder,
                onClick = { sendEvent(RemindersEvent.OnReminderClick(reminder)) },
                onDeleteClick = { sendEvent(RemindersEvent.OnDeleteReminder(reminder.word)) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun DeleteAllRemindersDialog(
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
        title = { Text(stringResource(R.string.delete_all_reminders_title)) },
        text = { Text(stringResource(R.string.delete_all_reminders_message)) }
    )
}

@Composable
private fun RemindersLoading(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun RemindersEmpty(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(MaterialTheme.spacing.default),
        verticalArrangement = Arrangement.spacedBy(
            MaterialTheme.spacing.small,
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.no_reminders),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.no_reminders_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RemindersError(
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
private fun RemindersScreenPreview() {
    ParrotTheme {
        Surface(Modifier.fillMaxSize()) {
            RemindersScreen(
                state = RemindersState.Content(
                    listOf(
                        WordReminderUi(
                            word = "serendipity",
                            partOfSpeech = "noun",
                            definition = "A happy discovery made by chance.",
                            reminder = Reminder(ReminderFrequency.DAILY, LocalTime.of(9, 0))
                        )
                    )
                ),
                snackbarHostState = remember { SnackbarHostState() },
                sendEvent = {}
            )
        }
    }
}
