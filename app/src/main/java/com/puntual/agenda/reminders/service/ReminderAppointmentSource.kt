package com.puntual.agenda.reminders.service

import com.puntual.agenda.reminders.entity.ReminderTarget

/**
 * De dónde leen los recordatorios las citas. La interfaz vive aquí para que
 * `reminders` no dependa de `appointments`.
 */
interface ReminderAppointmentSource {
    /** La cita pendiente con ese id, o null si no existe o ya no está pendiente. */
    suspend fun findById(id: Int): ReminderTarget?

    suspend fun allPending(): List<ReminderTarget>
}
