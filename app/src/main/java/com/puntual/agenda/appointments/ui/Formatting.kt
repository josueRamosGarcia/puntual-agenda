package com.puntual.agenda.appointments.ui

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.puntual.agenda.core.util.DateFormats
import java.time.LocalDate
import java.time.ZoneId

/** true si el teléfono muestra la hora en formato de 24 horas. */
@Composable
internal fun is24HourClock(): Boolean =
    DateFormat.is24HourFormat(LocalContext.current.applicationContext)

internal fun dateText(millis: Long): String =
    DateFormats.date(DateFormats.toLocal(millis, ZoneId.systemDefault()).toLocalDate(), LocalDate.now())

@Composable
internal fun timeText(millis: Long): String =
    DateFormats.time(DateFormats.toLocal(millis, ZoneId.systemDefault()).toLocalTime(), is24HourClock())
