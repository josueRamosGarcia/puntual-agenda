package com.puntual.agenda.appointments.repository

import com.puntual.agenda.appointments.entity.Appointment
import kotlinx.coroutines.flow.Flow

/** Acceso a las citas guardadas. Sin reglas de negocio: eso va en la capa service. */
interface AppointmentRepository {
    /** Citas pendientes, de la más próxima a la más lejana. */
    fun observePending(): Flow<List<Appointment>>

    /** Citas hechas, de la terminada más recientemente a la más antigua. */
    fun observeDone(): Flow<List<Appointment>>

    fun observeById(id: Int): Flow<Appointment?>

    suspend fun getById(id: Int): Appointment?

    suspend fun getPendingList(): List<Appointment>

    /** Guarda una cita nueva y devuelve su id. */
    suspend fun insert(appointment: Appointment): Long

    suspend fun update(appointment: Appointment)

    suspend fun deleteById(id: Int)
}
