package com.puntual.agenda.core.util

import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafelyTest {
    @Test
    fun returnsTheValueWhenNothingFails() {
        assertEquals(5, safely { 2 + 3 }.getOrNull())
    }

    @Test
    fun turnsAnErrorIntoAFailure() {
        val result = safely<Int> { error("falló") }
        assertTrue(result.isFailure)
        assertEquals("falló", result.exceptionOrNull()?.message)
    }

    @Test(expected = CancellationException::class)
    fun letsCancellationThrough() {
        safely<Int> { throw CancellationException("cancelado") }
    }
}
