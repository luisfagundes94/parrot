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
import com.luisfagundes.core.dictionary.domain.model.Word
import com.luisfagundes.feature.reminder.impl.R

@Composable
internal fun ReminderWordCard(
    word: Word,
    onChangeDefinition: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(modifier = modifier) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.default)) {
            Text(
                text = word.text,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(
                modifier = Modifier.height(MaterialTheme.spacing.small)
            )
            if (word.partOfSpeech.isNotBlank()) {
                Text(
                    text = word.partOfSpeech,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(text = word.definition)
            if (word.hasOtherDefinitions()) {
                TextButton(onClick = onChangeDefinition) {
                    Text(stringResource(R.string.change_definition))
                }
            }
        }
    }
}

private fun Word.hasOtherDefinitions() = meanings.any { meaning ->
    meaning.definitions.any {
        it.text.isNotBlank() && (meaning.partOfSpeech != partOfSpeech || it.text != definition)
    }
}
