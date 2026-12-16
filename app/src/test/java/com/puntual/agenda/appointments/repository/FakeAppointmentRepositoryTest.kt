package com.puntual.agenda.appointments.repository

import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.entity.AppointmentStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FakeAppointmentRepositoryTest {
    private val repository = FakeAppointmentRepository()

    private fun appointment(
        startAt: Long = 1_000,
        status: AppointmentStatus = AppointmentStatus.PENDING,
        completedAt: Long? = null,
    ) = Appointment(
        clients = "Ana",
        startAtMillis = startAt,
        status = status,
        createdAtMillis = 0,
        updatedAtMillis = 0,
        completedAtMillis = completedAt,
    )

    @Test
    fun insertAssignsIncreasingIds() = runTest {
        assertEquals(1L, repository.insert(appointment()))
        assertEquals(2L, repository.insert(appointment()))
    }

    @Test
    fun pendingExcludesDoneAndSortsBySoonest() = runTest {
        repository.insert(appointment(startAt = 3_000))
        repository.insert(appointment(startAt = 1_000))
        repository.insert(appointment(status = AppointmentStatus.DONE, completedAt = 500))

        val expected = listOf(1_000L, 3_000L)
        assertEquals(expected, repository.observePending().first().map { it.startAtMillis })
        assertEquals(expected, repository.getPendingList().map { it.startAtMillis })
    }

    @Test
    fun doneExcludesPendingAndSortsByMostRecent() = runTest {
        repository.insert(appointment(status = AppointmentStatus.DONE, completedAt = 100))
        repository.insert(appointment(status = AppointmentStatus.DONE, completedAt = 900))
        repository.insert(appointment())

        assertEquals(listOf(900L, 100L), repository.observeDone().first().map { it.completedAtMillis })
    }

    @Test
    fun updateReplacesStoredAppointment() = runTest {
        val id = repository.insert(appointment()).toInt()
        val changed = repository.getById(id)!!.copy(clients = "Luis")
        repository.update(changed)

        assertEquals(changed, repository.observeById(id).first())
    }

    @Test
    fun updateOfMissingAppointmentDoesNothing() = runTest {
        repository.update(appointment().copy(id = 99))

        assertNull(repository.getById(99))
    }

    @Test
    fun deleteRemovesAppointment() = runTest {
        val id = repository.insert(appointment()).toInt()
        repository.deleteById(id)

        assertNull(repository.getById(id))
        assertNull(repository.observeById(id).first())
    }
}
