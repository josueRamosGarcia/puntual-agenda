package com.puntual.agenda.appointments.controller

import com.puntual.agenda.appointments.entity.Appointment
import java.text.Normalizer

private val accents = Regex("\\p{Mn}+")

/** Minúsculas y sin tildes, para que "jose" encuentre "José". */
internal fun normalizeForSearch(text: String): String =
    accents.replace(Normalizer.normalize(text, Normalizer.Form.NFD), "").lowercase()

/**
 * Deja solo las citas cuyo cliente o situación contienen todas las palabras escritas.
 * Sin texto de búsqueda devuelve la lista completa.
 */
fun filterAppointments(appointments: List<Appointment>, query: String): List<Appointment> {
    val words = normalizeForSearch(query).split(' ').filter { it.isNotEmpty() }
    if (words.isEmpty()) return appointments
    return appointments.filter { appointment ->
        val text = normalizeForSearch("${appointment.clients} ${appointment.situation}")
        words.all { it in text }
    }
}
