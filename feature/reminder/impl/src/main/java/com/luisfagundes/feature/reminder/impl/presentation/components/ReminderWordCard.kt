package com.luisfagundes.feature.reminder.impl.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.feature.reminder.impl.R
import com.luisfagundes.feature.reminder.impl.presentation.state.DefinitionUi

@Composable
internal fun ReminderWordCard(
    word: String,
    definition: DefinitionUi,
    canChangeDefinition: Boolean,
    onChangeDefinition: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(modifier = modifier) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.default)) {
            Text(
                text = word,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(
                modifier = Modifier.height(MaterialTheme.spacing.small)
            )
            if (definition.partOfSpeech.isNotBlank()) {
                Text(
                    text = definition.partOfSpeech,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(text = definition.text)
            if (canChangeDefinition) {
                TextButton(onClick = onChangeDefinition) {
                    Text(stringResource(R.string.change_definition))
                }
            }
        }
    }
}
