package com.puntual.agenda.appointments.controller

import com.puntual.agenda.appointments.repository.FlakyAppointmentRepository
import com.puntual.agenda.appointments.service.AppointmentInput
import com.puntual.agenda.appointments.service.AppointmentService
import com.puntual.agenda.reminders.service.FakeReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentListViewModelTest {
    private val zone: ZoneId = ZoneOffset.UTC
    private val now = LocalDateTime.of(2026, 12, 16, 12, 0).atZone(zone).toInstant().toEpochMilli()
    private val hour = 3_600_000L
    private val repository = FlakyAppointmentRepository()
    private val service = AppointmentService(repository, FakeReminderScheduler()) { now }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun create(clients: String, situation: String = "", inHours: Long = 2) {
        service.create(AppointmentInput(clients, now + inHours * hour, situation))
    }

    private fun viewModel() = AppointmentListViewModel(service, { now }, { zone })

    /** Mantiene suscrito el estado (los StateFlow solo trabajan si alguien los observa). */
    private fun TestScope.observe(vm: AppointmentListViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.doneState.collect {} }
    }

    @Test
    fun showsAppointmentsAfterLoading() = runTest {
        create("Ana")
        val vm = viewModel()
        observe(vm)

        val state = vm.uiState.value
        assertFalse(state.loading)
        assertFalse(state.error)
        assertTrue(state.hasAppointments)
        assertEquals(1, state.grouped.days.single().appointments.size)
    }

    @Test
    fun withoutAppointmentsThereIsNothingToSearch() = runTest {
        val vm = viewModel()
        observe(vm)
        assertFalse(vm.uiState.value.hasAppointments)
        assertTrue(vm.uiState.value.grouped.isEmpty)
    }

    @Test
    fun searchFiltersTheListButKeepsHasAppointments() = runTest {
        create("Ana López")
        create("José Martínez", inHours = 3)
        val vm = viewModel()
        observe(vm)

        vm.onQueryChange("jose")
        val filtered = vm.uiState.value
        assertEquals("jose", filtered.query)
        assertEquals(listOf("José Martínez"), filtered.grouped.days.flatMap { it.appointments }.map { it.clients })

        vm.onQueryChange("nadie")
        val none = vm.uiState.value
        assertTrue(none.grouped.isEmpty)
        assertTrue(none.hasAppointments) // hay citas, solo que ninguna coincide

        vm.onQueryChange("")
        assertEquals(2, vm.uiState.value.grouped.days.flatMap { it.appointments }.size)
    }

    @Test
    fun readFailureShowsErrorAndRetryRecovers() = runTest {
        create("Ana")
        repository.failReads = true
        val vm = viewModel()
        observe(vm)

        assertTrue(vm.uiState.value.error)
        assertTrue(vm.doneState.value.error)

        repository.failReads = false
        vm.retry()

        assertFalse(vm.uiState.value.error)
        assertEquals(1, vm.uiState.value.grouped.days.single().appointments.size)
        assertFalse(vm.doneState.value.error)
    }
}
