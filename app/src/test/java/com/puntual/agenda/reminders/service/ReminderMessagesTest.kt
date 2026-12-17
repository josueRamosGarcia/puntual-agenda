package com.puntual.agenda.reminders.service

import com.puntual.agenda.reminders.entity.ReminderOffset
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class ReminderMessagesTest {
    private val zone: ZoneId = ZoneOffset.UTC

    // Miércoles 16 de diciembre de 2026, 12:00.
    private val now = millis(2026, 12, 16, 12, 0)

    private fun millis(y: Int, m: Int, d: Int, h: Int, min: Int) =
        LocalDateTime.of(y, m, d, h, min).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun appointmentLaterTodayIsToday() {
        val result = ReminderMessages.describeStart(millis(2026, 12, 16, 16, 30), now, zone, is24Hour = false)
        assertEquals(ReminderDay.TODAY, result.day)
        assertEquals("4:30 p. m.", result.timeText)
    }

    @Test
    fun appointmentTomorrowIsTomorrowEvenIfEarlyMorning() {
        val result = ReminderMessages.describeStart(millis(2026, 12, 17, 0, 15), now, zone, is24Hour = false)
        assertEquals(ReminderDay.TOMORROW, result.day)
        assertEquals("12:15 a. m.", result.timeText)
    }

    @Test
    fun laterAppointmentShowsTheDateInSpanish() {
        val result = ReminderMessages.describeStart(millis(2026, 12, 18, 9, 0), now, zone, is24Hour = false)
        assertEquals(ReminderDay.OTHER, result.day)
        assertEquals("viernes 18 de diciembre", result.dateText)
        assertEquals("9:00 a. m.", result.timeText)
    }

    @Test
    fun timeFollowsThePhoneClockFormat() {
        val result = ReminderMessages.describeStart(millis(2026, 12, 16, 16, 30), now, zone, is24Hour = true)
        assertEquals("16:30", result.timeText)
    }

    @Test
    fun dayIsJudgedInTheGivenTimeZone() {
        // 23:30 UTC del día 16 ya es día 17 en Madrid (UTC+1): para esa persona es "mañana".
        val madrid = ZoneId.of("Europe/Madrid")
        val result = ReminderMessages.describeStart(millis(2026, 12, 16, 23, 30), now, madrid, is24Hour = true)
        assertEquals(ReminderDay.TOMORROW, result.day)
        assertEquals("0:30", result.timeText)
    }

    @Test
    fun everyOffsetHasItsOwnTitle() {
        val titles = ReminderOffset.entries.map { ReminderMessages.titleRes(it) }
        assertEquals(ReminderOffset.entries.size, titles.toSet().size)
    }
}
