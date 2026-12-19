package com.luisfagundes.core.designsystem.ui.components

import androidx.compose.runtime.staticCompositionLocalOf

val LocalShowMessage = staticCompositionLocalOf<(String) -> Unit> { {} }
