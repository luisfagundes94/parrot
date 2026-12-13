package com.luisfagundes.core.designsystem.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.core.designsystem.ui.theme.spacing

@Composable
fun ParrotTopAppBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    navigationIcon: ImageVector? = null,
    navigationIconContentDescription: String? = null,
    onNavigationClick: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors()
) {
    TopAppBar(
        navigationIcon = {
            navigationIcon?.let {
                RoundIconButton(
                    imageVector = navigationIcon,
                    contentDescription = navigationIconContentDescription,
                    onClick = onNavigationClick,
                    modifier = Modifier.padding(start = MaterialTheme.spacing.small)
                )
            }
        },
        title = {
            title?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = MaterialTheme.spacing.verySmall)
                )
            }
        },
        actions = actions,
        colors = colors,
        modifier = modifier
    )
}

@Composable
@PreviewLightDark
private fun ParrotTopAppBarPreview() {
    ParrotTheme {
        Surface {
            ParrotTopAppBar(
                title = "Title",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                navigationIconContentDescription = "Back",
                onNavigationClick = {}
            )
        }
    }
}
