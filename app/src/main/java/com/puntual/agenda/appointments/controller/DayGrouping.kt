package com.puntual.agenda.appointments.controller

import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.core.util.DateFormats
import java.time.LocalDate
import java.time.ZoneId

enum class DayKind { TODAY, TOMORROW, OTHER }

data class DayGroup(
    val date: LocalDate,
    val kind: DayKind,
    val appointments: List<Appointment>,
)

data class GroupedAppointments(
    val overdue: List<Appointment> = emptyList(),
    val days: List<DayGroup> = emptyList(),
) {
    val isEmpty: Boolean get() = overdue.isEmpty() && days.isEmpty()
}

/** Separa las citas pendientes en vencidas y en grupos por día, todo en orden de fecha. */
fun groupByDay(
    appointments: List<Appointment>,
    nowMillis: Long,
    zone: ZoneId,
): GroupedAppointments {
    val today = DateFormats.toLocal(nowMillis, zone).toLocalDate()
    val (overdue, upcoming) = appointments
        .sortedBy { it.startAtMillis }
        .partition { it.startAtMillis < nowMillis }
    val days = upcoming
        .groupBy { DateFormats.toLocal(it.startAtMillis, zone).toLocalDate() }
        .map { (date, items) ->
            val kind = when (date) {
                today -> DayKind.TODAY
                today.plusDays(1) -> DayKind.TOMORROW
                else -> DayKind.OTHER
            }
            DayGroup(date, kind, items)
        }
    return GroupedAppointments(overdue, days)
}
