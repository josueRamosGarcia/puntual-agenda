package com.puntual.agenda.reminders.service

import com.puntual.agenda.reminders.entity.ReminderTarget

/** Programador en memoria: recuerda qué citas tienen avisos y qué se le pidió. */
class FakeReminderScheduler : ReminderScheduler {
    val scheduled = mutableMapOf<Int, ReminderTarget>()
    val cancelled = mutableListOf<Int>()

    override fun schedule(target: ReminderTarget) {
        scheduled[target.id] = target
    }

    override fun cancel(appointmentId: Int) {
        scheduled.remove(appointmentId)
        cancelled += appointmentId
    }

    override fun rescheduleAll(targets: List<ReminderTarget>) {
        targets.forEach(::schedule)
    }
}
