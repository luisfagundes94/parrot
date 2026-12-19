package com.luisfagundes.parrot.navigation

import android.content.Intent

private const val WORD_DEEP_LINK_SCHEME = "parrot"
private const val WORD_DEEP_LINK_HOST = "word"

internal fun Intent.wordFromDeepLink(): String? {
    val uri = data?.takeIf { action == Intent.ACTION_VIEW } ?: return null
    if (uri.scheme != WORD_DEEP_LINK_SCHEME || uri.host != WORD_DEEP_LINK_HOST) return null
    return uri.pathSegments.firstOrNull()?.takeIf { it.isNotBlank() }
}
