package com.luisfagundes.feature.saved.impl.presentation.effect

import com.luisfagundes.core.common.presentation.arch.effect.UiEffect

internal sealed interface SavedWordEffect : UiEffect {
    data class NavigateToWordDetail(val word: String) : SavedWordEffect
    data class ShowMessage(val message: String) : SavedWordEffect
}
