package com.puntual.agenda.appointments.repository

import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.entity.AppointmentStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Repositorio en memoria para las pruebas unitarias (imita el comportamiento de Room). */
class FakeAppointmentRepository : AppointmentRepository {
    private val items = MutableStateFlow<Map<Int, Appointment>>(emptyMap())
    private var lastId = 0

    override fun observePending(): Flow<List<Appointment>> =
        items.map { it.pending() }.distinctUntilChanged()

    override fun observeDone(): Flow<List<Appointment>> =
        items.map { all ->
            all.values
                .filter { it.status == AppointmentStatus.DONE }
                .sortedByDescending { it.completedAtMillis }
        }.distinctUntilChanged()

    override fun observeById(id: Int): Flow<Appointment?> =
        items.map { it[id] }.distinctUntilChanged()

    override suspend fun getById(id: Int): Appointment? = items.value[id]

    override suspend fun getPendingList(): List<Appointment> = items.value.pending()

    override suspend fun insert(appointment: Appointment): Long {
        val id = if (appointment.id == 0) lastId + 1 else appointment.id
        check(id !in items.value) { "Ya existe una cita con id $id" }
        lastId = maxOf(lastId, id)
        items.update { it + (id to appointment.copy(id = id)) }
        return id.toLong()
    }

    override suspend fun update(appointment: Appointment) {
        // Igual que Room: si la cita no existe, no hace nada.
        items.update {
            if (appointment.id in it) it + (appointment.id to appointment) else it
        }
    }

    override suspend fun deleteById(id: Int) {
        items.update { it - id }
    }

    private fun Map<Int, Appointment>.pending() = values
        .filter { it.status == AppointmentStatus.PENDING }
        .sortedBy { it.startAtMillis }
}
