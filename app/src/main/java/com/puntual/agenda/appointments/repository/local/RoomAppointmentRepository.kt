package com.puntual.agenda.appointments.repository.local

import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.repository.AppointmentRepository
import com.puntual.agenda.core.database.AppDatabase
import kotlinx.coroutines.flow.Flow

/** Implementación de [AppointmentRepository] que guarda las citas con Room. */
class RoomAppointmentRepository(database: AppDatabase) : AppointmentRepository {
    private val dao = database.appointmentDao()

    override fun observePending(): Flow<List<Appointment>> = dao.observePending()

    override fun observeDone(): Flow<List<Appointment>> = dao.observeDone()

    override fun observeById(id: Int): Flow<Appointment?> = dao.observeById(id)

    override suspend fun getById(id: Int): Appointment? = dao.getById(id)

    override suspend fun getPendingList(): List<Appointment> = dao.getPendingList()

    override suspend fun insert(appointment: Appointment): Long = dao.insert(appointment)

    override suspend fun update(appointment: Appointment) = dao.update(appointment)

    override suspend fun deleteById(id: Int) = dao.deleteById(id)
}
