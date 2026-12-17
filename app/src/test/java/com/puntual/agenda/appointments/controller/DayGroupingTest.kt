package com.puntual.agenda.appointments.controller

import com.puntual.agenda.appointments.entity.Appointment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class DayGroupingTest {
    private val zone: ZoneId = ZoneOffset.ofHours(-6)

    private fun millis(day: Int, hour: Int, minute: Int = 0) =
        LocalDateTime.of(2026, 12, day, hour, minute).atZone(zone).toInstant().toEpochMilli()

    private fun appointment(id: Int, day: Int, hour: Int) =
        Appointment(id, "Ana", millis(day, hour), createdAtMillis = 0, updatedAtMillis = 0)

    private val now = millis(16, 12)

    @Test
    fun noAppointments() = assertTrue(groupByDay(emptyList(), now, zone).isEmpty)

    @Test
    fun earlierTodayIsOverdue() {
        val result = groupByDay(listOf(appointment(1, 16, 9)), now, zone)
        assertEquals(listOf(1), result.overdue.map { it.id })
        assertTrue(result.days.isEmpty())
    }

    @Test
    fun appointmentExactlyNowIsNotOverdue() {
        val result = groupByDay(listOf(appointment(1, 16, 12)), now, zone)
        assertTrue(result.overdue.isEmpty())
        assertEquals(DayKind.TODAY, result.days.single().kind)
    }

    @Test
    fun overdueFromSeveralDaysAreSortedOldestFirst() {
        val result = groupByDay(listOf(appointment(1, 15, 9), appointment(2, 10, 9)), now, zone)
        assertEquals(listOf(2, 1), result.overdue.map { it.id })
    }

    @Test
    fun todayTomorrowAndLaterDaysInOrder() {
        val input = listOf(
            appointment(4, 20, 8),
            appointment(2, 17, 9),
            appointment(3, 17, 18),
            appointment(1, 16, 15),
        )
        val result = groupByDay(input, now, zone)
        assertEquals(listOf(DayKind.TODAY, DayKind.TOMORROW, DayKind.OTHER), result.days.map { it.kind })
        assertEquals(listOf(listOf(1), listOf(2, 3), listOf(4)), result.days.map { g -> g.appointments.map { it.id } })
    }

    @Test
    fun dayIsDecidedInTheLocalZone() {
        // Las 23:30 locales del 16 ya son el 17 en UTC, pero la cita es de hoy.
        val late = Appointment(1, "Ana", millis(16, 23, 30), createdAtMillis = 0, updatedAtMillis = 0)
        assertEquals(DayKind.TODAY, groupByDay(listOf(late), now, zone).days.single().kind)
    }
}
