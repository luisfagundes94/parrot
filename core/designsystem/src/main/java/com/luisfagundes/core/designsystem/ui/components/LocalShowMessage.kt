package com.luisfagundes.core.designsystem.ui.components

import androidx.compose.runtime.staticCompositionLocalOf

/** Shows a short message that outlives the screen that asked for it. */
val LocalShowMessage = staticCompositionLocalOf<(String) -> Unit> { {} }
