package com.luisfagundes.feature.reminder.impl.presentation.screen

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luisfagundes.core.common.presentation.arch.compose.CollectUiEffects
import com.luisfagundes.core.designsystem.ui.components.LocalShowMessage
import com.luisfagundes.core.designsystem.ui.components.ParrotButton
import com.luisfagundes.core.designsystem.ui.components.ParrotTopAppBar
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.core.dictionary.domain.model.ChosenDefinition
import com.luisfagundes.core.dictionary.domain.model.Definition
import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.core.dictionary.domain.model.Word
import com.luisfagundes.feature.reminder.api.presentation.toDisplayText
import com.luisfagundes.feature.reminder.api.presentation.toLabel
import com.luisfagundes.feature.reminder.impl.R
import com.luisfagundes.feature.reminder.impl.presentation.components.DefinitionPickerSheet
import com.luisfagundes.feature.reminder.impl.presentation.components.NextReminderCard
import com.luisfagundes.feature.reminder.impl.presentation.components.ReminderFrequencySelector
import com.luisfagundes.feature.reminder.impl.presentation.components.ReminderTimeCard
import com.luisfagundes.feature.reminder.impl.presentation.components.ReminderWordCard
import com.luisfagundes.feature.reminder.impl.presentation.effect.WordReminderSettingsEffect
import com.luisfagundes.feature.reminder.impl.presentation.event.WordReminderSettingsEvent
import com.luisfagundes.feature.reminder.impl.presentation.state.DefaultReminderTime
import com.luisfagundes.feature.reminder.impl.presentation.state.WordReminderSettingsState
import com.luisfagundes.feature.reminder.impl.presentation.tools.hasNotificationPermission
import com.luisfagundes.feature.reminder.impl.presentation.tools.openAppNotificationSettings
import com.luisfagundes.feature.reminder.impl.presentation.viewmodel.WordReminderSettingsViewModel

@Composable
internal fun WordReminderSettingsScreen(
    viewModel: WordReminderSettingsViewModel,
    onNavigateBack: () -> Unit,
    onReminderSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val showMessage = LocalShowMessage.current
    var showPermissionDenied by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.dispatchEvent(WordReminderSettingsEvent.OnSaveReminderClick)
        else showPermissionDenied = true
    }

    val resources = LocalResources.current

    CollectUiEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            is WordReminderSettingsEffect.NavigateBack -> onNavigateBack()
            is WordReminderSettingsEffect.ReminderSaved -> {
                showMessage(
                    resources.getString(
                        R.string.reminder_set_message,
                        effect.reminder.frequency.toLabel(context),
                        effect.reminder.time.toDisplayText(context)
                    )
                )
                onReminderSaved()
            }
            is WordReminderSettingsEffect.ReminderTurnedOff -> {
                showMessage(resources.getString(R.string.reminder_turned_off_message))
                onNavigateBack()
            }
        }
    }

    WordReminderSettingsScreen(
        uiState = uiState,
        sendEvent = { event ->
            if (event is WordReminderSettingsEvent.OnSaveReminderClick &&
                !context.hasNotificationPermission()
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.dispatchEvent(event)
            }
        }
    )

    if (showPermissionDenied) {
        NotificationPermissionDeniedDialog(
            onDismiss = { showPermissionDenied = false },
            onOpenSettings = {
                showPermissionDenied = false
                context.openAppNotificationSettings()
            }
        )
    }
}

@Composable
private fun NotificationPermissionDeniedDialog(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.notification_permission_title)) },
        text = { Text(stringResource(R.string.notification_permission_message)) },
        confirmButton = {
            TextButton(onClick = onOpenSettings) {
                Text(stringResource(R.string.open_settings))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
internal fun WordReminderSettingsScreen(
    uiState: WordReminderSettingsState,
    sendEvent: (WordReminderSettingsEvent) -> Unit
) {
    Column {
        ParrotTopAppBar(
            title = stringResource(R.string.word_reminder_settings),
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            navigationIconContentDescription = stringResource(R.string.go_back),
            onNavigationClick = { sendEvent(WordReminderSettingsEvent.OnBackClick) }
        )
        when (uiState) {
            is WordReminderSettingsState.Loading -> WordReminderSettingsLoadingContent(
                modifier = Modifier.fillMaxSize()
            )

            is WordReminderSettingsState.Error -> WordReminderSettingsErrorContent(
                modifier = Modifier.fillMaxSize(),
                message = uiState.message,
                sendEvent = sendEvent
            )

            is WordReminderSettingsState.Content -> WordReminderSettingsContent(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(MaterialTheme.spacing.default),
                uiState = uiState,
                sendEvent = sendEvent
            )
        }
    }
}

@Composable
private fun WordReminderSettingsLoadingContent(modifier: Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun WordReminderSettingsErrorContent(
    modifier: Modifier,
    message: String,
    sendEvent: (WordReminderSettingsEvent) -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message
        )
        Spacer(
            modifier = Modifier.height(MaterialTheme.spacing.default)
        )
        ParrotButton(
            text = stringResource(R.string.try_again),
            onClick = { sendEvent(WordReminderSettingsEvent.OnRetrySavingReminder) }
        )
    }
}

@Composable
private fun WordReminderSettingsContent(
    modifier: Modifier,
    uiState: WordReminderSettingsState.Content,
    sendEvent: (WordReminderSettingsEvent) -> Unit
) {
    var showDefinitions by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            ReminderWordCard(
                word = uiState.word,
                onChangeDefinition = { showDefinitions = true },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(
                modifier = Modifier.height(MaterialTheme.spacing.default)
            )
            Text(
                text = stringResource(R.string.how_often)
            )
            Spacer(
                modifier = Modifier.height(MaterialTheme.spacing.default)
            )
            ReminderFrequencySelector(
                selectedFrequency = uiState.selectedFrequency,
                onSelect = { sendEvent(WordReminderSettingsEvent.OnFrequencySelected(it)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(
                modifier = Modifier.height(MaterialTheme.spacing.default)
            )
            ReminderTimeCard(
                selectedTime = uiState.selectedTime,
                onTimeSelected = { sendEvent(WordReminderSettingsEvent.OnTimeSelected(it)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(
                modifier = Modifier.height(MaterialTheme.spacing.default)
            )
            val nextReminder = uiState.nextReminder
            if (nextReminder != null) {
                NextReminderCard(
                    nextReminder = nextReminder,
                    frequency = uiState.selectedFrequency,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        ParrotButton(
            text = stringResource(R.string.save_reminder),
            onClick = { sendEvent(WordReminderSettingsEvent.OnSaveReminderClick) },
            modifier = Modifier.fillMaxWidth()
        )
        if (uiState.word.reminder != null) {
            TextButton(
                onClick = { sendEvent(WordReminderSettingsEvent.OnTurnOffReminderClick) },
                modifier = Modifier.fillMaxWidth().padding(MaterialTheme.spacing.default)
            ) {
                Text(
                    text = stringResource(R.string.turn_off_reminder),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    if (showDefinitions) {
        DefinitionPickerSheet(
            meanings = uiState.word.meanings,
            selected = uiState.word.chosenOrFirst,
            onSelect = {
                sendEvent(WordReminderSettingsEvent.OnDefinitionSelected(it))
                showDefinitions = false
            },
            onDismiss = { showDefinitions = false }
        )
    }
}

@Composable
@PreviewLightDark
internal fun WordReminderSettingsContentPreview() {
    ParrotTheme {
        Surface {
            WordReminderSettingsScreen(
                uiState = WordReminderSettingsState.Content(
                    word = Word(
                        text = "serendipity",
                        chosen = ChosenDefinition(
                            "noun",
                            Definition("The chance discovery of good things.", null)
                        ),
                        reminder = Reminder(ReminderFrequency.DAILY, DefaultReminderTime)
                    )
                ),
                sendEvent = {}
            )
        }
    }
}