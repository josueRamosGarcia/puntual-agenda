package com.puntual.agenda.appointments.controller

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class PostponeOptionsTest {
    private val zone: ZoneId = ZoneOffset.ofHours(-6)

    private fun millis(day: Int, hour: Int) =
        LocalDateTime.of(2026, 12, day, hour, 30).atZone(zone).toInstant().toEpochMilli()

    private val now = millis(16, 12)

    @Test
    fun appointmentTodayGoesToTomorrow() =
        assertEquals(PostponeOptions(millis(17, 16), true, millis(23, 16)), postponeOptions(millis(16, 16), now, zone))

    @Test
    fun overdueAppointmentCountsFromToday() =
        assertEquals(PostponeOptions(millis(17, 9), true, millis(23, 9)), postponeOptions(millis(3, 9), now, zone))

    @Test
    fun futureAppointmentIsNeverMovedEarlier() =
        assertEquals(PostponeOptions(millis(21, 10), false, millis(27, 10)), postponeOptions(millis(20, 10), now, zone))
}
