package com.puntual.agenda.reminders.service

import com.puntual.agenda.reminders.entity.ReminderOffset

/**
 * Código único y reproducible de cada aviso: `id * 10 + índice`.
 * Sirve para cancelar una alarma sin guardar nada extra, y también
 * como id de la notificación (cada aviso es independiente).
 */
fun requestCode(appointmentId: Int, offset: ReminderOffset): Int = appointmentId * 10 + offset.index

/** Los 5 códigos posibles de una cita, hayan sido programados o no. */
fun requestCodes(appointmentId: Int): List<Int> =
    ReminderOffset.entries.map { requestCode(appointmentId, it) }
