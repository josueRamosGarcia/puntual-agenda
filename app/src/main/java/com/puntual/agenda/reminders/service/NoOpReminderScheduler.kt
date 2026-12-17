package com.puntual.agenda.reminders.service

import com.puntual.agenda.reminders.entity.ReminderTarget

/** Programador que no hace nada. En la Fase 5 se reemplaza por uno con AlarmManager. */
class NoOpReminderScheduler : ReminderScheduler {
    override fun schedule(target: ReminderTarget) = Unit

    override fun cancel(appointmentId: Int) = Unit

    override fun rescheduleAll(targets: List<ReminderTarget>) = Unit
}
