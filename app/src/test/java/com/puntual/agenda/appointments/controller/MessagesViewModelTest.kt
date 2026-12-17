package com.puntual.agenda.appointments.controller

import com.puntual.agenda.appointments.repository.FlakyAppointmentRepository
import com.puntual.agenda.appointments.service.AppointmentInput
import com.puntual.agenda.appointments.service.AppointmentService
import com.puntual.agenda.appointments.service.SaveResult
import com.puntual.agenda.reminders.service.FakeReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MessagesViewModelTest {
    private val now = 1_000_000L
    private val repository = FlakyAppointmentRepository()
    private val service = AppointmentService(repository, FakeReminderScheduler()) { now }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun doneAppointment(): Int {
        val id = (service.create(AppointmentInput("Ana", 5_000_000L)) as SaveResult.Success).id
        service.markDone(id)
        return id
    }

    @Test
    fun reopeningShowsTheReopenedMessage() = runTest {
        val vm = MessagesViewModel(service)
        vm.reopen(doneAppointment())
        assertTrue(vm.message.value is UiMessage.Reopened)
    }

    @Test
    fun reopeningWithAFailingDatabaseShowsAFriendlyMessage() = runTest {
        val vm = MessagesViewModel(service)
        val id = doneAppointment()
        repository.failWrites = true
        vm.reopen(id)
        assertTrue(vm.message.value is UiMessage.Failed)
    }

    @Test
    fun undoWithAFailingDatabaseShowsAFriendlyMessage() = runTest {
        val vm = MessagesViewModel(service)
        val id = doneAppointment()
        repository.failWrites = true
        vm.undo(UiMessage.MarkedDone(id))
        assertTrue(vm.message.value is UiMessage.Failed)
    }

    @Test
    fun dismissOnlyClearsTheSameMessage() = runTest {
        val vm = MessagesViewModel(service)
        val first = UiMessage.Saved()
        vm.show(first)
        vm.dismiss(UiMessage.Saved())
        assertTrue(vm.message.value === first)
        vm.dismiss(first)
        assertNull(vm.message.value)
    }
}
