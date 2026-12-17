package com.puntual.agenda.appointments.controller

import androidx.lifecycle.SavedStateHandle
import com.puntual.agenda.appointments.repository.FakeAppointmentRepository
import com.puntual.agenda.appointments.repository.FlakyAppointmentRepository
import com.puntual.agenda.appointments.service.AppointmentInput
import com.puntual.agenda.appointments.service.AppointmentService
import com.puntual.agenda.appointments.service.ClientsError
import com.puntual.agenda.appointments.service.StartError
import com.puntual.agenda.reminders.service.FakeReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentFormViewModelTest {
    private val zone: ZoneId = ZoneOffset.UTC
    private val now = LocalDateTime.of(2026, 12, 16, 12, 0).atZone(zone).toInstant().toEpochMilli()
    private val repository = FakeAppointmentRepository()
    private val service = AppointmentService(repository, FakeReminderScheduler()) { now }

    private fun viewModel(id: Int? = null, handle: SavedStateHandle = SavedStateHandle()) =
        AppointmentFormViewModel(id, service, handle, { now }, { zone })

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun newAppointmentDefaultsToTomorrowAtNine() {
        val state = viewModel().uiState.value
        assertEquals(LocalDate.of(2026, 12, 17), state.date)
        assertEquals(LocalTime.of(9, 0), state.time)
    }

    @Test
    fun savingWithoutClientShowsErrorAndTypingClearsIt() {
        val vm = viewModel()
        vm.save()
        assertEquals(ClientsError.EMPTY, vm.uiState.value.errors.clients)
        assertFalse(vm.uiState.value.saving)

        vm.onClientsChange("A")
        assertEquals(null, vm.uiState.value.errors.clients)
    }

    @Test
    fun pastDateShowsError() {
        val vm = viewModel()
        vm.onClientsChange("Ana")
        vm.onDateChange(LocalDate.of(2026, 12, 10))
        vm.save()
        assertEquals(StartError.IN_THE_PAST, vm.uiState.value.errors.start)
    }

    @Test
    fun doubleSaveCreatesOneAppointment() = runBlocking {
        val vm = viewModel()
        vm.onClientsChange("Ana")
        vm.save()
        vm.save()
        assertEquals(FormOutcome.SAVED, vm.uiState.value.outcome)
        assertEquals(1, repository.getPendingList().size)
    }

    @Test
    fun editingLoadsTheAppointment() = runBlocking {
        service.create(AppointmentInput("Luis", now + 3_600_000, "Firma", "Copia"))
        val state = viewModel(id = 1).uiState.value
        assertFalse(state.loading)
        assertEquals("Luis", state.clients)
        assertEquals(LocalTime.of(13, 0), state.time)
        assertEquals("Copia", state.comments)
    }

    @Test
    fun editingAMissingAppointmentReportsNotFound() =
        assertEquals(FormOutcome.NOT_FOUND, viewModel(id = 99).uiState.value.outcome)

    @Test
    fun typedDataSurvivesRecreationWithTheSameSavedState() = runBlocking {
        service.create(AppointmentInput("Luis", now + 3_600_000))
        val handle = SavedStateHandle()
        viewModel(id = 1, handle = handle).onClientsChange("Luis y Ana")
        assertEquals("Luis y Ana", viewModel(id = 1, handle = handle).uiState.value.clients)
    }

    @Test
    fun saveFailureShowsMessageAndAllowsTryingAgain() = runBlocking {
        val flaky = FlakyAppointmentRepository()
        val flakyService = AppointmentService(flaky, FakeReminderScheduler()) { now }
        val vm = AppointmentFormViewModel(null, flakyService, SavedStateHandle(), { now }, { zone })
        vm.onClientsChange("Ana")

        flaky.failWrites = true
        vm.save()
        assertTrue(vm.uiState.value.saveFailed)
        assertFalse(vm.uiState.value.saving)
        assertEquals(null, vm.uiState.value.outcome)

        // Al escribir de nuevo el aviso desaparece, y al reintentar se guarda.
        vm.onSituationChange("Esperando")
        assertFalse(vm.uiState.value.saveFailed)
        flaky.failWrites = false
        vm.save()
        assertEquals(FormOutcome.SAVED, vm.uiState.value.outcome)
    }

    @Test
    fun loadFailureIsReported() = runBlocking {
        val flaky = FlakyAppointmentRepository()
        val flakyService = AppointmentService(flaky, FakeReminderScheduler()) { now }
        flaky.failReads = true
        val vm = AppointmentFormViewModel(1, flakyService, SavedStateHandle(), { now }, { zone })
        assertTrue(vm.uiState.value.loadFailed)
        assertFalse(vm.uiState.value.loading)
    }
}
