package com.puntual.agenda.core.navigation

/** Direcciones de todas las pantallas de la app. */
object Routes {
    const val APPOINTMENTS = "citas"
    const val DONE = "hechas"
    const val SETTINGS = "ajustes"

    const val ARG_ID = "id"
    const val NEW_APPOINTMENT = "cita/nueva"
    const val APPOINTMENT_DETAIL = "cita/{$ARG_ID}"
    const val EDIT_APPOINTMENT = "cita/{$ARG_ID}/editar"

    fun appointmentDetail(id: Int) = "cita/$id"
    fun editAppointment(id: Int) = "cita/$id/editar"
}
