package com.luisfagundes.feature.word.impl.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.luisfagundes.core.designsystem.ui.components.ParrotTopAppBar
import com.luisfagundes.core.designsystem.ui.components.RoundIconButton
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.feature.word.impl.R

@Composable
internal fun WordDetailTopBar(
    isBookmarked: Boolean?,
    onBackClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ParrotTopAppBar(
        modifier = modifier,
        navigationIcon = {
            RoundIconButton(
                onClick = onBackClick,
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.go_back)
            )
        },
        actions = {
            if (isBookmarked != null) {
                RoundIconButton(
                    onClick = onBookmarkClick,
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(
                        if (isBookmarked) R.string.remove_bookmark else R.string.bookmark_word
                    )
                )
            }
        }
    )
}

@Composable
@PreviewLightDark
private fun WordDetailTopBarPreview() {
    ParrotTheme {
        Surface {
            WordDetailTopBar(
                isBookmarked = false,
                onBackClick = {},
                onBookmarkClick = {}
            )
        }
    }
}
