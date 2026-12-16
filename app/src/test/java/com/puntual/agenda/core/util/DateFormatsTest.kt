package com.puntual.agenda.core.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class DateFormatsTest {
    private val today = LocalDate.of(2026, 12, 14)

    @Test
    fun dateInSpanish() =
        assertEquals("miércoles 16 de diciembre", DateFormats.date(LocalDate.of(2026, 12, 16), today))

    @Test
    fun dateFromAnotherYearShowsTheYear() =
        assertEquals("viernes 1 de enero de 2027", DateFormats.date(LocalDate.of(2027, 1, 1), today))

    @Test
    fun time24Hours() {
        assertEquals("16:30", DateFormats.time(LocalTime.of(16, 30), is24Hour = true))
        assertEquals("9:05", DateFormats.time(LocalTime.of(9, 5), is24Hour = true))
    }

    @Test
    fun time12Hours() {
        assertEquals("4:30 p. m.", DateFormats.time(LocalTime.of(16, 30), is24Hour = false))
        assertEquals("12:00 a. m.", DateFormats.time(LocalTime.MIDNIGHT, is24Hour = false))
        assertEquals("12:00 p. m.", DateFormats.time(LocalTime.NOON, is24Hour = false))
    }
}
