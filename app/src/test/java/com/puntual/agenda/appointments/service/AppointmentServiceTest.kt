package com.puntual.agenda.appointments.service

import com.puntual.agenda.appointments.entity.AppointmentStatus
import com.puntual.agenda.appointments.repository.FakeAppointmentRepository
import com.puntual.agenda.reminders.service.FakeReminderScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppointmentServiceTest {
    private var now = 1_000_000L
    private val repository = FakeAppointmentRepository()
    private val scheduler = FakeReminderScheduler()
    private val service = AppointmentService(repository, scheduler) { now }

    private suspend fun create(start: Long = 5_000_000L): Int =
        (service.create(AppointmentInput("Ana", start)) as SaveResult.Success).id

    @Test
    fun createSavesTrimmedDataAndSchedules() = runTest {
        val result = service.create(AppointmentInput("  Ana  ", 5_000_000L, " Firma ", " Llevar copia "))

        val saved = repository.getById((result as SaveResult.Success).id)!!
        assertEquals("Ana", saved.clients)
        assertEquals("Firma", saved.situation)
        assertEquals("Llevar copia", saved.comments)
        assertEquals(now, saved.createdAtMillis)
        assertEquals(5_000_000L, scheduler.scheduled[saved.id]?.startAtMillis)
    }

    @Test
    fun invalidCreateSavesAndSchedulesNothing() = runTest {
        val result = service.create(AppointmentInput(" ", 5_000_000L))

        assertEquals(SaveResult.Invalid(ValidationErrors(clients = ClientsError.EMPTY)), result)
        assertTrue(repository.getPendingList().isEmpty())
        assertTrue(scheduler.scheduled.isEmpty())
    }

    @Test
    fun updateReschedules() = runTest {
        val id = create()
        service.update(id, AppointmentInput("Luis", 9_000_000L))

        assertEquals("Luis", repository.getById(id)!!.clients)
        assertEquals(9_000_000L, scheduler.scheduled[id]?.startAtMillis)
    }

    @Test
    fun overdueAppointmentCanBeEditedKeepingItsDate() = runTest {
        val id = create()
        now = 6_000_000L
        assertEquals(SaveResult.Success(id), service.update(id, AppointmentInput("Luis", 5_000_000L)))
    }

    @Test
    fun updateToPastDateIsRejected() = runTest {
        val id = create()
        val result = service.update(id, AppointmentInput("Ana", now - 1))

        assertEquals(SaveResult.Invalid(ValidationErrors(start = StartError.IN_THE_PAST)), result)
        assertEquals(5_000_000L, repository.getById(id)!!.startAtMillis)
    }

    @Test
    fun updateOfMissingAppointment() = runTest {
        assertEquals(SaveResult.NotFound, service.update(99, AppointmentInput("Ana", 5_000_000L)))
    }

    @Test
    fun editingDoneAppointmentDoesNotScheduleReminders() = runTest {
        val id = create()
        service.markDone(id)
        service.update(id, AppointmentInput("Luis", 9_000_000L))

        assertFalse(id in scheduler.scheduled)
    }

    @Test
    fun postponeChangesDateCountsAndReschedules() = runTest {
        val id = create()
        val result = service.postpone(id, 8_000_000L)

        assertEquals(PostponeResult.Success(5_000_000L), result)
        val saved = repository.getById(id)!!
        assertEquals(8_000_000L, saved.startAtMillis)
        assertEquals(1, saved.postponedCount)
        assertEquals(8_000_000L, scheduler.scheduled[id]?.startAtMillis)
    }

    @Test
    fun postponeToThePastIsRejected() = runTest {
        val id = create()
        assertEquals(PostponeResult.InThePast, service.postpone(id, now))
        assertEquals(0, repository.getById(id)!!.postponedCount)
    }

    @Test
    fun undoPostponeRestoresDateAndCount() = runTest {
        val id = create()
        service.postpone(id, 8_000_000L)

        assertTrue(service.undoPostpone(id, 5_000_000L, 8_000_000L))
        val saved = repository.getById(id)!!
        assertEquals(5_000_000L, saved.startAtMillis)
        assertEquals(0, saved.postponedCount)
        assertEquals(5_000_000L, scheduler.scheduled[id]?.startAtMillis)
    }

    @Test
    fun undoPostponeDoesNothingIfDateChangedAgain() = runTest {
        val id = create()
        service.postpone(id, 8_000_000L)
        service.postpone(id, 9_000_000L)

        assertFalse(service.undoPostpone(id, 5_000_000L, 8_000_000L))
        assertEquals(9_000_000L, repository.getById(id)!!.startAtMillis)
    }

    @Test
    fun markDoneCancels() = runTest {
        val id = create()
        assertTrue(service.markDone(id))

        val saved = repository.getById(id)!!
        assertEquals(AppointmentStatus.DONE, saved.status)
        assertEquals(now, saved.completedAtMillis)
        assertFalse(id in scheduler.scheduled)
        assertTrue(id in scheduler.cancelled)
    }

    @Test
    fun markDoneTwiceKeepsFirstCompletionTime() = runTest {
        val id = create()
        service.markDone(id)
        now += 500

        assertFalse(service.markDone(id))
        assertEquals(1_000_000L, repository.getById(id)!!.completedAtMillis)
    }

    @Test
    fun reopenReschedules() = runTest {
        val id = create()
        service.markDone(id)
        assertTrue(service.reopen(id))

        val saved = repository.getById(id)!!
        assertEquals(AppointmentStatus.PENDING, saved.status)
        assertNull(saved.completedAtMillis)
        assertTrue(id in scheduler.scheduled)
    }

    @Test
    fun deleteCancels() = runTest {
        val id = create()
        service.delete(id)

        assertNull(repository.getById(id))
        assertFalse(id in scheduler.scheduled)
        assertTrue(id in scheduler.cancelled)
    }

    @Test
    fun flowsReflectChanges() = runTest {
        val id = create()
        assertEquals(listOf(id), service.observePending().first().map { it.id })
        service.markDone(id)
        assertEquals(listOf(id), service.observeDone().first().map { it.id })
        assertEquals(AppointmentStatus.DONE, service.observe(id).first()?.status)
    }

    @Test
    fun rescheduleAllOnlyIncludesPending() = runTest {
        val pending = create()
        val done = create()
        service.markDone(done)
        scheduler.scheduled.clear()

        service.rescheduleAllReminders()
        assertEquals(setOf(pending), scheduler.scheduled.keys)
    }

    @Test
    fun reminderSourceOnlyFindsPending() = runTest {
        val id = create()
        val source = AppointmentReminderSource(repository)
        assertEquals(id, source.findById(id)?.id)

        service.markDone(id)
        assertNull(source.findById(id))
        assertTrue(source.allPending().isEmpty())
    }

    /** Programador del sistema que siempre falla (por ejemplo, sin permiso para alarmas). */
    private class BrokenScheduler : com.puntual.agenda.reminders.service.ReminderScheduler {
        override fun schedule(target: com.puntual.agenda.reminders.entity.ReminderTarget) = error("sin alarmas")
        override fun cancel(appointmentId: Int) = error("sin alarmas")
        override fun rescheduleAll(targets: List<com.puntual.agenda.reminders.entity.ReminderTarget>) = error("sin alarmas")
    }

    @Test
    fun aFailingSchedulerDoesNotHideASavedAppointment() = runTest {
        val brokenService = AppointmentService(repository, BrokenScheduler()) { now }

        val created = brokenService.create(AppointmentInput("Ana", 5_000_000L))
        val id = (created as SaveResult.Success).id
        assertEquals("Ana", repository.getById(id)?.clients)

        assertTrue(brokenService.markDone(id))
        assertEquals(AppointmentStatus.DONE, repository.getById(id)?.status)

        brokenService.delete(id)
        assertNull(repository.getById(id))
    }
}
