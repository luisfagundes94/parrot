package com.luisfagundes.feature.word.impl.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luisfagundes.core.common.presentation.arch.compose.CollectUiEffects
import com.luisfagundes.core.designsystem.ui.components.ParrotButton
import com.luisfagundes.core.designsystem.ui.components.RoundIconButton
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.feature.word.impl.R
import com.luisfagundes.feature.word.impl.presentation.components.NextReminderCard
import com.luisfagundes.feature.word.impl.presentation.components.ReminderFrequencySelector
import com.luisfagundes.feature.word.impl.presentation.components.ReminderTimeCard
import com.luisfagundes.feature.word.impl.presentation.components.ReminderWordCard
import com.luisfagundes.feature.word.impl.presentation.effect.WordReminderSettingsEffect
import com.luisfagundes.feature.word.impl.presentation.event.WordReminderSettingsEvent
import com.luisfagundes.feature.word.impl.presentation.state.WordReminderSettingsState
import com.luisfagundes.feature.word.impl.presentation.viewmodel.WordReminderSettingsViewModel

@Composable
internal fun WordReminderSettingsScreen(
    viewModel: WordReminderSettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CollectUiEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            is WordReminderSettingsEffect.NavigateBack -> onNavigateBack()
        }
    }

    WordReminderSettingsScreen(
        uiState = uiState,
        sendEvent = viewModel::dispatchEvent
    )
}

@Composable
internal fun WordReminderSettingsScreen(
    uiState: WordReminderSettingsState,
    sendEvent: (WordReminderSettingsEvent) -> Unit
) {
    Column {
        TopAppBar(
            navigationIcon = {
                RoundIconButton(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.go_back),
                    onClick = { sendEvent(WordReminderSettingsEvent.OnBackClick) }
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.word_reminder_settings),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = MaterialTheme.spacing.verySmall)
                )
            }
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
                    .fillMaxWidth()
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
        Button(
            onClick = { sendEvent(WordReminderSettingsEvent.OnRetrySavingReminder) }
        ) {
            Text(
                text = stringResource(R.string.try_again)
            )
        }
    }
}

@Composable
private fun WordReminderSettingsContent(
    modifier: Modifier,
    uiState: WordReminderSettingsState.Content,
    sendEvent: (WordReminderSettingsEvent) -> Unit
) {
    Column(
        modifier = modifier
    ) {
        ReminderWordCard(
            word = uiState.word,
            description = uiState.description,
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
        NextReminderCard(
            nextReminder = "Sat, Nov 7 at 9:00 AM",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(
            modifier = Modifier.weight(1f)
        )
        ParrotButton(
            text = stringResource(R.string.save_reminder),
            onClick = {},
            modifier = Modifier.fillMaxWidth()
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
                    word = "serendipity",
                    description = "noun · the chance discovery of good things"
                ),
                sendEvent = {}
            )
        }
    }
}