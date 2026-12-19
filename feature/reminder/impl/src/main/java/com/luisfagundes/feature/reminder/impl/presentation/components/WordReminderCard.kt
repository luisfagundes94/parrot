package com.luisfagundes.feature.reminder.impl.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.core.dictionary.domain.model.Reminder
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.feature.reminder.api.presentation.toDisplayText
import com.luisfagundes.feature.reminder.api.presentation.toLabel
import com.luisfagundes.feature.reminder.impl.R
import com.luisfagundes.feature.reminder.impl.presentation.state.WordReminderUi
import com.luisfagundes.feature.reminder.impl.presentation.tools.toDisplayText
import java.time.LocalTime

@Composable
internal fun WordReminderCard(
    reminder: WordReminderUi,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.default)) {
            Text(
                text = reminder.word,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (reminder.definition.isNotBlank()) {
                Text(
                    text = reminder.definition,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.default),
            color = MaterialTheme.colorScheme.outlineVariant
        )
        ReminderRow(reminder = reminder, onClick = onClick, onDeleteClick = onDeleteClick)
    }
}

@Composable
private fun ReminderRow(
    reminder: WordReminderUi,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val context = LocalContext.current
    val time = reminder.reminder.time.toDisplayText(context)
    val schedule = reminder.nextRun?.let { nextRun ->
        stringResource(
            R.string.next_reminder_date,
            nextRun.toLocalDate().toDisplayText(),
            nextRun.toLocalTime().toDisplayText(context)
        )
    } ?: time

    ListItem(
        headlineContent = { Text(schedule) },
        supportingContent = { Text(reminder.reminder.frequency.toLabel(context)) },
        leadingContent = {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        trailingContent = {
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_reminder, reminder.word)
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick)
    )
}

@Composable
@PreviewLightDark
private fun WordReminderCardPreview() {
    ParrotTheme {
        WordReminderCard(
            reminder = WordReminderUi(
                word = "serendipity",
                partOfSpeech = "noun",
                definition = "A happy discovery made by chance.",
                reminder = Reminder(ReminderFrequency.DAILY, LocalTime.of(9, 0))
            ),
            onClick = {},
            onDeleteClick = {}
        )
    }
}
