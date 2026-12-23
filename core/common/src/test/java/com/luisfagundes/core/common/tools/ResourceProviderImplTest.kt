package com.luisfagundes.core.common.tools

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class ResourceProviderImplTest {

    private val context = mockk<Context>()
    private val resourceProvider = ResourceProviderImpl(context)

    @Test
    fun `getString formats each param into its own placeholder`() {
        // Given
        every { context.resources.getString(RES_ID, *anyVararg()) } answers {
            "%1\$s at %2\$s".format(*secondArg<Array<Any>>())
        }

        // When
        val result = resourceProvider.getString(RES_ID, "Monday", "09:00")

        // Then
        assertEquals("Monday at 09:00", result)
    }

    private companion object {
        const val RES_ID = 1
    }
}
