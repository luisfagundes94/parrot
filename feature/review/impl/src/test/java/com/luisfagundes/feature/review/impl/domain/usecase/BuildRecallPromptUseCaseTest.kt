package com.luisfagundes.feature.review.impl.domain.usecase

import com.luisfagundes.core.dictionary.domain.model.fakeWord
import com.luisfagundes.core.dictionary.domain.model.Definition
import com.luisfagundes.core.dictionary.domain.model.ChosenDefinition
import com.luisfagundes.core.dictionary.domain.model.Word
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class BuildRecallPromptUseCaseTest {

    private val buildPrompt = BuildRecallPromptUseCase()

    @Test
    fun `blanks the word and its simple endings in the sentence`() {
        // When
        val prompt = buildPrompt(word("walk", example = "Walk on. She walked home."))

        // Then
        assertEquals("$BLANK on. She $BLANK home.", prompt.sentence)
        assertTrue(prompt.accepts(" Walk "))
        assertTrue(prompt.accepts("walked"))
        assertFalse(prompt.accepts("walking"))
    }

    @Test
    fun `leaves out a sentence that does not use the word`() {
        // When
        val prompt = buildPrompt(word("cat", example = "A category of its own."))

        // Then
        assertNull(prompt.sentence)
        assertEquals(setOf("cat"), prompt.acceptedAnswers)
    }

    @Test
    fun `blanks the word inside the definition`() {
        // When
        val prompt = buildPrompt(word("happiness", definition = "Happiness is a feeling."))

        // Then
        assertEquals("$BLANK is a feeling.", prompt.definition)
    }

    private fun word(
        text: String,
        definition: String = "A meaning.",
        example: String? = null,
    ) = fakeWord.copy(
        text = text,
        chosen = ChosenDefinition("noun", Definition(definition, example)),
    )
}
