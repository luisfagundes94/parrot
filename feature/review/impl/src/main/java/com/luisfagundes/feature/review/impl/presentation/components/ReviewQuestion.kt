package com.luisfagundes.feature.review.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.luisfagundes.core.designsystem.ui.components.ParrotButton
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.core.designsystem.ui.tokens.ParrotButtonDefaults
import com.luisfagundes.feature.review.impl.R
import com.luisfagundes.feature.review.impl.domain.model.ReviewStage
import com.luisfagundes.feature.review.impl.presentation.event.ReviewSessionEvent
import com.luisfagundes.feature.review.impl.presentation.state.ReviewCard

/** One card: the question scrolls, the answer buttons stay at the bottom. */
@Composable
internal fun ReviewQuestion(
    card: ReviewCard,
    sendEvent: (ReviewSessionEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (card.stage) {
        ReviewStage.RECOGNITION -> RecognitionQuestion(card, sendEvent, modifier)
        ReviewStage.RECALL -> RecallQuestion(card, sendEvent, modifier)
    }
}

@Composable
private fun RecognitionQuestion(
    card: ReviewCard,
    sendEvent: (ReviewSessionEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    QuestionLayout(
        modifier = modifier,
        content = {
            WordWithAudio(card.word) { sendEvent(ReviewSessionEvent.OnPlayAudioClick) }
            PartOfSpeech(card.partOfSpeech)
            if (card.isRevealed) {
                CenteredText(card.definition)
                card.example?.let { CenteredText(it, isSecondary = true) }
            }
        },
        actions = {
            if (card.isRevealed) {
                Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.default)) {
                    OutlinedButton(
                        onClick = { sendEvent(ReviewSessionEvent.OnForgotClick) },
                        modifier = Modifier
                            .weight(1f)
                            .heightOfButton()
                    ) {
                        Text(
                            text = stringResource(R.string.forgot),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    ParrotButton(
                        text = stringResource(R.string.got_it),
                        onClick = { sendEvent(ReviewSessionEvent.OnRememberedClick) },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                ParrotButton(
                    text = stringResource(R.string.show_meaning),
                    onClick = { sendEvent(ReviewSessionEvent.OnRevealClick) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}

@Composable
private fun RecallQuestion(
    card: ReviewCard,
    sendEvent: (ReviewSessionEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var answer by rememberSaveable(card.turn) { mutableStateOf("") }
    var showHint by rememberSaveable(card.turn) { mutableStateOf(false) }
    val isChecked = card.isCorrect != null

    QuestionLayout(
        modifier = modifier,
        content = {
            PartOfSpeech(card.partOfSpeech)
            CenteredText(card.prompt.definition)
            card.prompt.sentence?.let { CenteredText(it, isSecondary = true) }
            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it },
                label = { Text(stringResource(R.string.type_the_word)) },
                singleLine = true,
                readOnly = isChecked,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    // Keeps the keyboard from suggesting the answer; the text is not masked.
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { sendEvent(ReviewSessionEvent.OnCheckClick(answer)) }
                ),
                modifier = Modifier.fillMaxWidth()
            )
            when {
                card.isCorrect != null -> Result(card, card.isCorrect) {
                    sendEvent(ReviewSessionEvent.OnPlayAudioClick)
                }
                showHint -> CenteredText(
                    stringResource(R.string.hint_text, card.word.take(1), card.word.length),
                    isSecondary = true
                )
                else -> TextButton(onClick = { showHint = true }) {
                    Text(stringResource(R.string.hint))
                }
            }
        },
        actions = {
            when (card.isCorrect) {
                null -> ParrotButton(
                    text = stringResource(
                        if (answer.isBlank()) R.string.show_answer else R.string.check
                    ),
                    onClick = { sendEvent(ReviewSessionEvent.OnCheckClick(answer)) },
                    modifier = Modifier.fillMaxWidth()
                )
                else -> {
                    ParrotButton(
                        text = stringResource(R.string.continue_label),
                        onClick = { sendEvent(ReviewSessionEvent.OnContinueClick) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (card.isCorrect == false && answer.isNotBlank()) {
                        TextButton(onClick = { sendEvent(ReviewSessionEvent.OnOverrideClick) }) {
                            Text(stringResource(R.string.i_was_right))
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun QuestionLayout(
    content: @Composable () -> Unit,
    actions: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(MaterialTheme.spacing.default),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.default),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(
                MaterialTheme.spacing.default,
                Alignment.CenterVertically
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            content()
        }
        actions()
    }
}

@Composable
private fun Result(card: ReviewCard, isCorrect: Boolean, onPlayAudioClick: () -> Unit) {
    val color = if (isCorrect) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = color
        )
        Text(
            text = stringResource(if (isCorrect) R.string.correct else R.string.not_quite),
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
    }
    WordWithAudio(card.word, onPlayAudioClick)
}

@Composable
private fun WordWithAudio(word: String, onPlayAudioClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = word,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f, fill = false)
        )
        IconButton(onClick = onPlayAudioClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = stringResource(R.string.play_pronunciation)
            )
        }
    }
}

@Composable
private fun PartOfSpeech(partOfSpeech: String) {
    if (partOfSpeech.isNotBlank()) {
        Text(
            text = partOfSpeech,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CenteredText(text: String, isSecondary: Boolean = false) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = if (isSecondary) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        textAlign = TextAlign.Center
    )
}

private fun Modifier.heightOfButton() = height(ParrotButtonDefaults.ButtonHeight)
