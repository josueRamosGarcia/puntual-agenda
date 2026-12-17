package com.puntual.agenda.appointments.repository

import com.puntual.agenda.appointments.entity.Appointment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/**
 * Repositorio de prueba que puede "romperse" a voluntad, para comprobar que la app
 * muestra un mensaje amable en vez de cerrarse cuando la base de datos falla.
 */
class FlakyAppointmentRepository(
    private val inner: AppointmentRepository = FakeAppointmentRepository(),
) : AppointmentRepository {
    var failReads = false
    var failWrites = false

    private fun <T> Flow<T>.maybeFail(): Flow<T> = flow {
        if (failReads) throw IllegalStateException("Fallo de lectura de prueba")
        emitAll(this@maybeFail)
    }

    override fun observePending() = inner.observePending().maybeFail()

    override fun observeDone() = inner.observeDone().maybeFail()

    override fun observeById(id: Int) = inner.observeById(id).maybeFail()

    override suspend fun getById(id: Int): Appointment? {
        if (failReads) throw IllegalStateException("Fallo de lectura de prueba")
        return inner.getById(id)
    }

    override suspend fun getPendingList(): List<Appointment> {
        if (failReads) throw IllegalStateException("Fallo de lectura de prueba")
        return inner.getPendingList()
    }

    override suspend fun insert(appointment: Appointment): Long {
        if (failWrites) throw IllegalStateException("Fallo de escritura de prueba")
        return inner.insert(appointment)
    }

    override suspend fun update(appointment: Appointment) {
        if (failWrites) throw IllegalStateException("Fallo de escritura de prueba")
        inner.update(appointment)
    }

    override suspend fun deleteById(id: Int) {
        if (failWrites) throw IllegalStateException("Fallo de escritura de prueba")
        inner.deleteById(id)
    }
}
