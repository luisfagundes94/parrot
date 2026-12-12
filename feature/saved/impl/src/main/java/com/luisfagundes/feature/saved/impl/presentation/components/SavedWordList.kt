package com.luisfagundes.feature.saved.impl.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.feature.saved.impl.R

@Composable
internal fun SavedWordList(
    words: List<SavedWord>,
    onWordClick: (String) -> Unit,
    onDeleteWord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(items = words, key = { it.word }) { word ->
            SwipeToDeleteWordItem(
                savedWord = word,
                onClick = { onWordClick(word.word) },
                onDelete = { onDeleteWord(word.word) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun SwipeToDeleteWordItem(
    savedWord: SavedWord,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnDelete = rememberUpdatedState(onDelete)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                currentOnDelete.value()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = { DeleteBackground() },
        modifier = modifier
    ) {
        SavedWordItem(savedWord = savedWord, onClick = onClick)
    }
}

@Composable
private fun DeleteBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = MaterialTheme.spacing.default),
        contentAlignment = Alignment.CenterEnd
    ) {
        Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = stringResource(R.string.delete_word),
            tint = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}

@Composable
private fun SavedWordItem(
    savedWord: SavedWord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val details = listOf(savedWord.partOfSpeech, savedWord.definition)
        .filter { it.isNotBlank() }
        .joinToString(" · ")

    Column(modifier = modifier.background(MaterialTheme.colorScheme.surface)) {
        ListItem(
            headlineContent = {
                Text(
                    text = savedWord.word,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            supportingContent = if (details.isNotEmpty()) {
                {
                    Text(
                        text = details,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
@PreviewLightDark
private fun SavedWordListPreview() {
    ParrotTheme {
        Surface {
            SavedWordList(
                words = listOf(
                    SavedWord("serendipity", "noun", "A happy discovery made by chance."),
                    SavedWord("resilient", "adjective", "Able to recover quickly."),
                    SavedWord("ephemeral", "", ""),
                ),
                onWordClick = {},
                onDeleteWord = {}
            )
        }
    }
}
