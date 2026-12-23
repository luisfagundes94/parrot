package com.luisfagundes.feature.reminder.impl.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.core.dictionary.domain.model.ChosenDefinition
import com.luisfagundes.core.dictionary.domain.model.Meaning
import com.luisfagundes.feature.reminder.impl.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DefinitionPickerSheet(
    meanings: List<Meaning>,
    selected: ChosenDefinition?,
    onSelect: (ChosenDefinition) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn {
            item {
                Text(
                    text = stringResource(R.string.choose_definition),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.default)
                )
            }
            meanings.groupBy { it.partOfSpeech }.forEach { (partOfSpeech, group) ->
                val definitions = group.flatMap { it.definitions }
                    .filter { it.text.isNotBlank() }
                    .distinctBy { it.text }
                item {
                    Text(
                        text = partOfSpeech,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(MaterialTheme.spacing.default)
                    )
                }
                items(definitions) { definition ->
                    val isSelected =
                        partOfSpeech == selected?.partOfSpeech && definition.text == selected.definition.text
                    ListItem(
                        headlineContent = { Text(definition.text) },
                        leadingContent = { RadioButton(selected = isSelected, onClick = null) },
                        modifier = Modifier.selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = { onSelect(ChosenDefinition(partOfSpeech, definition)) }
                        )
                    )
                }
            }
        }
    }
}
