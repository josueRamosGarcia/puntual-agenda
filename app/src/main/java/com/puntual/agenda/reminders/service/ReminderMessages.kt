package com.puntual.agenda.reminders.service

import androidx.annotation.StringRes
import com.puntual.agenda.R
import com.puntual.agenda.core.util.DateFormats
import com.puntual.agenda.reminders.entity.ReminderOffset
import java.time.ZoneId

/** Si la cita es hoy, mañana u otro día (respecto a "ahora"). */
enum class ReminderDay { TODAY, TOMORROW, OTHER }

/** Cuándo es la cita, ya separado en piezas para armar la frase con strings.xml. */
data class ReminderWhen(
    val day: ReminderDay,
    /** "martes 16 de diciembre" */
    val dateText: String,
    /** "4:30 p. m." o "16:30", según el teléfono */
    val timeText: String,
)

/** Textos de las notificaciones. Es lógica pura: se prueba sin Android. */
object ReminderMessages {
    fun describeStart(startAtMillis: Long, nowMillis: Long, zone: ZoneId, is24Hour: Boolean): ReminderWhen {
        val start = DateFormats.toLocal(startAtMillis, zone)
        val today = DateFormats.toLocal(nowMillis, zone).toLocalDate()
        val date = start.toLocalDate()
        val day = when (date) {
            today -> ReminderDay.TODAY
            today.plusDays(1) -> ReminderDay.TOMORROW
            else -> ReminderDay.OTHER
        }
        return ReminderWhen(
            day = day,
            dateText = DateFormats.date(date, today),
            timeText = DateFormats.time(start.toLocalTime(), is24Hour),
        )
    }

    /** Título de la notificación: "Cita en 3 horas", "Cita en 10 minutos"... */
    @StringRes
    fun titleRes(offset: ReminderOffset): Int = when (offset) {
        ReminderOffset.HOURS_24 -> R.string.notification_title_24_hours
        ReminderOffset.HOURS_12 -> R.string.notification_title_12_hours
        ReminderOffset.HOURS_3 -> R.string.notification_title_3_hours
        ReminderOffset.HOURS_1 -> R.string.notification_title_1_hour
        ReminderOffset.MINUTES_10 -> R.string.notification_title_10_minutes
    }
}
