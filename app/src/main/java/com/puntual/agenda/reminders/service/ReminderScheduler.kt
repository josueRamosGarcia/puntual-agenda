package com.puntual.agenda.reminders.service

import com.puntual.agenda.reminders.entity.ReminderTarget

/** Programa y cancela los avisos de las citas. */
interface ReminderScheduler {
    /** Deja programados los avisos futuros de [target], reemplazando los que tuviera. */
    fun schedule(target: ReminderTarget)

    fun cancel(appointmentId: Int)

    fun rescheduleAll(targets: List<ReminderTarget>)
}
