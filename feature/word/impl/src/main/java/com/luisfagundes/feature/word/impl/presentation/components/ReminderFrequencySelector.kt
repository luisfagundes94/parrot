package com.luisfagundes.feature.word.impl.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
    onSelect: (ReminderFrequency) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val options = ReminderFrequency.entries.map { it.toLabel(LocalContext.current) }

    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, label ->
            SegmentedButton(
                selected = index == selectedIndex,
                onClick = { selectedIndex = index; onSelect(ReminderFrequency.entries[index]) },
                shape = RoundedCornerShape(MaterialTheme.spacing.default),
                icon = {},
                border = BorderStroke(0.dp, Color.Transparent),
                label = { Text(label, fontWeight = FontWeight.SemiBold) }
            )
        }
    }
}
