package com.luisfagundes.core.designsystem.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.luisfagundes.core.designsystem.ui.tokens.ParrotButtonDefaults

@Composable
fun ParrotButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(ParrotButtonDefaults.ButtonHeight),
        enabled = enabled
    ) {
        icon?.let { Icon(imageVector = it, contentDescription = null) }
        Text(text = text, style = MaterialTheme.typography.titleMedium)
    }
}