package com.puntual.agenda.appointments.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.service.AppointmentService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.ZoneId

data class AppointmentListUiState(
    val loading: Boolean = true,
    /** No se pudieron leer las citas: la pantalla ofrece "Intentar de nuevo". */
    val error: Boolean = false,
    /** Citas que coinciden con la búsqueda, agrupadas por día. */
    val grouped: GroupedAppointments = GroupedAppointments(),
    /** Texto escrito en "Buscar cliente". */
    val query: String = "",
    /** Hay citas pendientes, coincidan o no con la búsqueda. */
    val hasAppointments: Boolean = false,
)

data class DoneListUiState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val appointments: List<Appointment> = emptyList(),
)

/** Estado de las pestañas "Citas" y "Hechas". */
@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentListViewModel(
    service: AppointmentService,
    now: () -> Long,
    zone: () -> ZoneId,
) : ViewModel() {
    private val query = MutableStateFlow("")

    // Cada cambio de este número vuelve a empezar a leer las citas ("Intentar de nuevo").
    private val attempt = MutableStateFlow(0)

    val uiState: StateFlow<AppointmentListUiState> =
        attempt.flatMapLatest {
            combine(service.observePending(), ticker(now), query) { pending, time, text ->
                AppointmentListUiState(
                    loading = false,
                    grouped = groupByDay(filterAppointments(pending, text), time, zone()),
                    query = text,
                    hasAppointments = pending.isNotEmpty(),
                )
            }
                .onStart { emit(AppointmentListUiState(query = query.value)) }
                .catch { emit(AppointmentListUiState(loading = false, error = true, query = query.value)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppointmentListUiState())

    val doneState: StateFlow<DoneListUiState> =
        attempt.flatMapLatest {
            service.observeDone()
                .map { DoneListUiState(loading = false, appointments = it) }
                .onStart { emit(DoneListUiState()) }
                .catch { emit(DoneListUiState(loading = false, error = true)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DoneListUiState())

    fun onQueryChange(text: String) {
        query.value = text
    }

    /** "Intentar de nuevo" después de un error al leer las citas. */
    fun retry() {
        attempt.update { it + 1 }
    }
}
