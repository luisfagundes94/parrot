package com.luisfagundes.feature.search.impl.presentation.components

import android.widget.Toast
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.luisfagundes.feature.search.impl.R

private const val PRIVACY_POLICY_URL = "https://luisfagundes94.github.io/parrot/"

@Composable
internal fun PrivacyPolicyLink(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val unavailableMessage = stringResource(R.string.privacy_policy_unavailable)

    TextButton(
        onClick = {
            runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) }
                .onFailure {
                    Toast.makeText(context, unavailableMessage, Toast.LENGTH_SHORT).show()
                }
        },
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.privacy_policy),
            style = MaterialTheme.typography.labelMedium
        )
    }
}
