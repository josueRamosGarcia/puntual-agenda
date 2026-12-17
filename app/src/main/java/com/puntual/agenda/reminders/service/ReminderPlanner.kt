package com.puntual.agenda.reminders.service

import com.puntual.agenda.reminders.entity.PlannedReminder
import com.puntual.agenda.reminders.entity.ReminderOffset

/** Calcula los avisos de una cita. Es lógica pura: no usa Android ni el reloj real. */
object ReminderPlanner {
    private const val MILLIS_PER_MINUTE = 60_000L

    /** Momento en el que corresponde el aviso [offset], haya pasado ya o no. */
    fun triggerAt(startAtMillis: Long, offset: ReminderOffset): Long =
        startAtMillis - offset.minutesBefore * MILLIS_PER_MINUTE

    /** Solo los avisos que todavía están en el futuro, del primero al último. */
    fun plan(startAtMillis: Long, nowMillis: Long): List<PlannedReminder> =
        ReminderOffset.entries
            .map { PlannedReminder(it, triggerAt(startAtMillis, it)) }
            .filter { it.triggerAtMillis > nowMillis }
            .sortedBy { it.triggerAtMillis }
}
