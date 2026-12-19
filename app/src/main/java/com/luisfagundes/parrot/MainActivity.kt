package com.luisfagundes.parrot

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.luisfagundes.core.designsystem.ui.theme.ParrotTheme
import com.luisfagundes.core.navigation.EntryProviderInstaller
import com.luisfagundes.parrot.navigation.AppNavigation
import com.luisfagundes.parrot.navigation.wordFromDeepLink
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var installers: @JvmSuppressWildcards Set<EntryProviderInstaller>

    private var deepLinkWord by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) deepLinkWord = intent.wordFromDeepLink()
        setContent {
            ParrotTheme {
                AppNavigation(
                    installers = installers,
                    deepLinkWord = deepLinkWord,
                    onDeepLinkHandled = { deepLinkWord = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkWord = intent.wordFromDeepLink()
    }
}
