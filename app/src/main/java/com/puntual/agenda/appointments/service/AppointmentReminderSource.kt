package com.puntual.agenda.appointments.service

import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.entity.AppointmentStatus
import com.puntual.agenda.appointments.repository.AppointmentRepository
import com.puntual.agenda.reminders.entity.ReminderTarget
import com.puntual.agenda.reminders.service.ReminderAppointmentSource

internal fun Appointment.toReminderTarget() = ReminderTarget(
    id = id,
    clients = clients,
    startAtMillis = startAtMillis,
    situation = situation,
)

/** Adaptador: le da a `reminders` las citas pendientes, leyéndolas del repositorio. */
class AppointmentReminderSource(
    private val repository: AppointmentRepository,
) : ReminderAppointmentSource {
    override suspend fun findById(id: Int): ReminderTarget? =
        repository.getById(id)
            ?.takeIf { it.status == AppointmentStatus.PENDING }
            ?.toReminderTarget()

    override suspend fun allPending(): List<ReminderTarget> =
        repository.getPendingList().map { it.toReminderTarget() }
}
