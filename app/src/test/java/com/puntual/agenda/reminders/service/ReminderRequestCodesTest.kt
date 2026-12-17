package com.puntual.agenda.reminders.service

import com.puntual.agenda.reminders.entity.ReminderOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderRequestCodesTest {
    @Test
    fun codeIsIdTimesTenPlusOffsetIndex() {
        assertEquals(70, requestCode(7, ReminderOffset.HOURS_24))
        assertEquals(73, requestCode(7, ReminderOffset.HOURS_1))
        assertEquals(74, requestCode(7, ReminderOffset.MINUTES_10))
        assertEquals(1234, requestCode(123, ReminderOffset.MINUTES_10))
    }

    @Test
    fun anAppointmentHasFiveConsecutiveCodes() {
        assertEquals(listOf(50, 51, 52, 53, 54), requestCodes(5))
    }

    @Test
    fun codesNeverCollideBetweenAppointments() {
        val all = (1..500).flatMap { requestCodes(it) }
        assertEquals(all.size, all.toSet().size)
    }

    @Test
    fun offsetIndexRoundTrips() {
        ReminderOffset.entries.forEach { assertEquals(it, ReminderOffset.fromIndex(it.index)) }
        assertNull(ReminderOffset.fromIndex(-1))
        assertNull(ReminderOffset.fromIndex(5))
    }
}
