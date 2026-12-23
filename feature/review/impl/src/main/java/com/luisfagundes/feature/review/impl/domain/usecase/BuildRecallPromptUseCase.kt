package com.luisfagundes.feature.review.impl.domain.usecase

import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.feature.review.impl.domain.model.RecallPrompt
import java.util.Locale
import javax.inject.Inject

internal const val BLANK = "_______"

internal class BuildRecallPromptUseCase @Inject constructor() {

    operator fun invoke(word: SavedWord): RecallPrompt {
        // The word as a whole word, optionally with a simple ending.
        val forms = Regex(
            "(?<!\\p{L})${Regex.escape(word.text)}(?:s|es|d|ed|ing)?(?!\\p{L})",
            RegexOption.IGNORE_CASE,
        )
        val example = word.example.orEmpty()
        val formsInExample = forms.findAll(example).map { it.value }.toList()

        return RecallPrompt(
            definition = forms.replace(word.definition, BLANK),
            sentence = if (formsInExample.isEmpty()) null else forms.replace(example, BLANK),
            acceptedAnswers = (formsInExample + word.text)
                .map { it.lowercase(Locale.ROOT) }
                .toSet(),
        )
    }
}
