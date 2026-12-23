package com.luisfagundes.feature.review.impl.tools

import com.luisfagundes.core.common.speech.WordSpeaker

internal class FakeWordSpeaker : WordSpeaker {
    val spoken = mutableListOf<String>()

    override suspend fun speak(word: String): Result<Unit> {
        spoken += word
        return Result.success(Unit)
    }

    override fun release() = Unit
}
