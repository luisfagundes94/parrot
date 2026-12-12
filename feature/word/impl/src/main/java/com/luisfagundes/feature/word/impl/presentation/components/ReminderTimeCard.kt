package com.luisfagundes.feature.word.impl.presentation.components

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.feature.word.impl.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private const val TIME_PATTERN_24_HOUR = "HH:mm"
private const val TIME_PATTERN_12_HOUR = "h:mm a"
private val DefaultReminderTime: LocalTime = LocalTime.of(9, 0)

@Composable
internal fun ReminderTimeCard(
    selectedTime: LocalTime?,
    onTimeSelected: (LocalTime) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    val time = selectedTime ?: DefaultReminderTime
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)

    ElevatedCard(
        onClick = { showDialog = true },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.default)
        ) {
            Text(text = stringResource(R.string.time))
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = time.format(
                    DateTimeFormatter.ofPattern(
                        if (is24Hour) TIME_PATTERN_24_HOUR else TIME_PATTERN_12_HOUR
                    )
                ),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null
            )
        }
    }

    if (showDialog) {
        ReminderTimePickerDialog(
            initialTime = time,
            is24Hour = is24Hour,
            onConfirm = {
                onTimeSelected(it)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
private fun ReminderTimePickerDialog(
    initialTime: LocalTime,
    is24Hour: Boolean,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = is24Hour
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }
            ) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        title = { Text(stringResource(R.string.select_time)) },
        text = { TimePicker(state = state) }
    )
}
