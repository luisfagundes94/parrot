package com.luisfagundes.feature.review.impl.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.luisfagundes.core.designsystem.ui.components.ParrotButton
import com.luisfagundes.core.designsystem.ui.theme.spacing
import com.luisfagundes.feature.review.impl.R
import com.luisfagundes.feature.review.impl.presentation.event.ReviewSessionEvent
import com.luisfagundes.feature.review.impl.presentation.state.ReviewSessionState

@Composable
internal fun ReviewSummary(
    summary: ReviewSessionState.Summary,
    sendEvent: (ReviewSessionEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(MaterialTheme.spacing.default),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.default),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(
                MaterialTheme.spacing.small,
                Alignment.CenterVertically
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = stringResource(R.string.session_complete),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
            }
            item {
                Text(
                    text = pluralStringResource(
                        R.plurals.remembered_of_reviewed,
                        summary.reviewed,
                        summary.remembered,
                        summary.reviewed
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
            if (summary.toPractice.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.keep_practicing),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = MaterialTheme.spacing.default)
                    )
                }
                items(summary.toPractice, key = { it }) { word ->
                    ListItem(
                        headlineContent = { Text(word) },
                        modifier = Modifier.clickable {
                            sendEvent(ReviewSessionEvent.OnWordClick(word))
                        }
                    )
                }
            }
        }
        if (summary.hasMore) {
            ParrotButton(
                text = stringResource(R.string.continue_label),
                onClick = { sendEvent(ReviewSessionEvent.OnPracticeMoreClick) },
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = { sendEvent(ReviewSessionEvent.OnCloseClick) }) {
                Text(stringResource(R.string.done))
            }
        } else {
            ParrotButton(
                text = stringResource(R.string.done),
                onClick = { sendEvent(ReviewSessionEvent.OnCloseClick) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
