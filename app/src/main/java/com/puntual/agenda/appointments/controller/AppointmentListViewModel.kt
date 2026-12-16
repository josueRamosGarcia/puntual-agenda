package com.puntual.agenda.appointments.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.service.AppointmentService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.ZoneId

data class AppointmentListUiState(
    val loading: Boolean = true,
    val grouped: GroupedAppointments = GroupedAppointments(),
)

data class DoneListUiState(
    val loading: Boolean = true,
    val appointments: List<Appointment> = emptyList(),
)

/** Estado de las pestañas "Citas" y "Hechas". */
class AppointmentListViewModel(
    service: AppointmentService,
    now: () -> Long,
    zone: () -> ZoneId,
) : ViewModel() {
    val uiState: StateFlow<AppointmentListUiState> =
        combine(service.observePending(), ticker(now)) { pending, time ->
            AppointmentListUiState(loading = false, grouped = groupByDay(pending, time, zone()))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppointmentListUiState())

    val doneState: StateFlow<DoneListUiState> =
        service.observeDone()
            .map { DoneListUiState(loading = false, appointments = it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DoneListUiState())
}
