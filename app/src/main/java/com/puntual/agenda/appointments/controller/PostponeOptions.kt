package com.puntual.agenda.appointments.controller

import com.puntual.agenda.core.util.DateFormats
import java.time.ZoneId

/**
 * Fechas que se ofrecen al posponer.
 * @param nextDayIsTomorrow true si [nextDayMillis] es mañana; false si es "un día después".
 */
data class PostponeOptions(
    val nextDayMillis: Long,
    val nextDayIsTomorrow: Boolean,
    val nextWeekMillis: Long,
)

/**
 * Se cuenta desde el día de la cita o desde hoy, lo que sea más tarde: así una cita vencida
 * pasa a mañana y una cita futura nunca se adelanta. La hora se conserva.
 */
fun postponeOptions(startAtMillis: Long, nowMillis: Long, zone: ZoneId): PostponeOptions {
    val start = DateFormats.toLocal(startAtMillis, zone)
    val today = DateFormats.toLocal(nowMillis, zone).toLocalDate()
    val base = maxOf(start.toLocalDate(), today)
    val time = start.toLocalTime()
    return PostponeOptions(
        nextDayMillis = DateFormats.toMillis(base.plusDays(1), time, zone),
        nextDayIsTomorrow = base == today,
        nextWeekMillis = DateFormats.toMillis(base.plusWeeks(1), time, zone),
    )
}
