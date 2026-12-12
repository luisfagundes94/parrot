package com.luisfagundes.feature.word.impl.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.feature.word.impl.domain.speech.ReminderFrequency
import com.luisfagundes.feature.word.impl.presentation.tools.toLabel

@Composable
internal fun ReminderFrequencySelector(
    selectedFrequency: ReminderFrequency?,
    onSelect: (ReminderFrequency) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        ReminderFrequency.entries.forEach { option ->
            SegmentedButton(
                selected = selectedFrequency == option,
                onClick = { onSelect(option) },
                shape = RoundedCornerShape(MaterialTheme.spacing.default),
                border = BorderStroke(0.dp, Color.Transparent),
                label = {
                    Text(
                        text = option.toLabel(LocalContext.current),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        }
    }
}
