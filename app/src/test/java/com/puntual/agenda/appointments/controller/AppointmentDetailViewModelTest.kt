package com.puntual.agenda.appointments.controller

import com.puntual.agenda.appointments.repository.FlakyAppointmentRepository
import com.puntual.agenda.appointments.service.AppointmentInput
import com.puntual.agenda.appointments.service.AppointmentService
import com.puntual.agenda.appointments.service.SaveResult
import com.puntual.agenda.reminders.service.FakeReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

/** Si la base de datos falla, el detalle avisa con un evento y no se cierra la app. */
@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentDetailViewModelTest {
    private val zone: ZoneId = ZoneOffset.UTC
    private val now = LocalDateTime.of(2026, 12, 16, 12, 0).atZone(zone).toInstant().toEpochMilli()
    private val repository = FlakyAppointmentRepository()
    private val service = AppointmentService(repository, FakeReminderScheduler()) { now }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun createdId(): Int {
        val result = service.create(AppointmentInput("Ana", now + 2 * 3_600_000L))
        return (result as SaveResult.Success).id
    }

    private fun viewModel(id: Int) = AppointmentDetailViewModel(id, service, { now }, { zone })

    @Test
    fun markDoneReportsSuccess() = runTest {
        val vm = viewModel(createdId())
        vm.markDone()
        assertEquals(DetailEvent.MarkedDone, vm.event.value)
    }

    @Test
    fun markDoneFailureReportsFailed() = runTest {
        val vm = viewModel(createdId())
        repository.failWrites = true
        vm.markDone()
        assertEquals(DetailEvent.Failed, vm.event.value)
    }

    @Test
    fun postponeFailureReportsFailed() = runTest {
        val vm = viewModel(createdId())
        repository.failWrites = true
        vm.postpone(now + 24 * 3_600_000L)
        assertEquals(DetailEvent.Failed, vm.event.value)
    }

    @Test
    fun deleteFailureReportsFailedAndKeepsTheAppointmentVisible() = runTest {
        val vm = viewModel(createdId())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        repository.failWrites = true
        vm.delete()
        assertEquals(DetailEvent.Failed, vm.event.value)
        assertTrue(vm.uiState.value is DetailUiState.Content)
    }

    @Test
    fun readFailureShowsErrorAndRetryRecovers() = runTest {
        val id = createdId()
        repository.failReads = true
        val vm = viewModel(id)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(DetailUiState.Error, vm.uiState.value)

        repository.failReads = false
        vm.retry()
        assertTrue(vm.uiState.value is DetailUiState.Content)
    }
}
