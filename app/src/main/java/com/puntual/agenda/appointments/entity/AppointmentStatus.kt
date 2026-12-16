package com.puntual.agenda.appointments.entity

/** Estado de una cita. Room lo guarda en la base de datos por su nombre. */
enum class AppointmentStatus {
    PENDING,
    DONE,
}
