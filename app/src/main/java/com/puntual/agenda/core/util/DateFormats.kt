package com.puntual.agenda.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formato de fechas y horas en español, igual sea cual sea el idioma del teléfono. */
object DateFormats {
    private val spanish: Locale = Locale.forLanguageTag("es")
    private val day = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", spanish)
    private val dayWithYear = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", spanish)
    private val time24 = DateTimeFormatter.ofPattern("H:mm", spanish)
    private val time12 = DateTimeFormatter.ofPattern("h:mm", spanish)

    /** "martes 16 de diciembre". El año solo se muestra si no es el actual. */
    fun date(date: LocalDate, today: LocalDate): String =
        (if (date.year == today.year) day else dayWithYear).format(date)

    /** "16:30" o "4:30 p. m.", según el ajuste del teléfono. */
    fun time(time: LocalTime, is24Hour: Boolean): String = when {
        is24Hour -> time24.format(time)
        time.hour < 12 -> "${time12.format(time)} a. m."
        else -> "${time12.format(time)} p. m."
    }

    fun toLocal(millis: Long, zone: ZoneId): LocalDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), zone)

    fun toMillis(date: LocalDate, time: LocalTime, zone: ZoneId): Long =
        date.atTime(time).atZone(zone).toInstant().toEpochMilli()
}
