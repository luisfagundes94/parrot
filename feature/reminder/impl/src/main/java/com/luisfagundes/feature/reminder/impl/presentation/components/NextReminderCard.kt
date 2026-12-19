package com.luisfagundes.feature.reminder.impl.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.core.dictionary.domain.model.ReminderFrequency
import com.luisfagundes.feature.reminder.api.presentation.toDisplayText
import com.luisfagundes.feature.reminder.impl.R
import com.luisfagundes.feature.reminder.impl.presentation.tools.toDisplayText
import java.time.ZonedDateTime

@Composable
internal fun NextReminderCard(
    nextReminder: ZonedDateTime,
    frequency: ReminderFrequency,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.default)) {
            Text(text = stringResource(R.string.next_reminder))
            Text(
                text = stringResource(
                    R.string.next_reminder_date,
                    nextReminder.toLocalDate().toDisplayText(),
                    nextReminder.toLocalTime().toDisplayText(context)
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = stringResource(frequency.toDescription()))
        }
    }
}

@StringRes
private fun ReminderFrequency.toDescription(): Int = when (this) {
    ReminderFrequency.DAILY -> R.string.next_reminder_daily_description
    ReminderFrequency.WEEKLY -> R.string.next_reminder_weekly_description
    ReminderFrequency.MONTHLY -> R.string.next_reminder_monthly_description
}
