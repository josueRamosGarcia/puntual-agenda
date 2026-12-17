package com.puntual.agenda.appointments.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.entity.AppointmentStatus
import com.puntual.agenda.appointments.service.AppointmentService
import com.puntual.agenda.appointments.service.PostponeResult
import com.puntual.agenda.reminders.entity.ReminderOffset
import com.puntual.agenda.reminders.service.ReminderPlanner
import com.puntual.agenda.core.util.safely
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.ZoneId

/** Un renglón de la sección "Avisos". */
data class ReminderRow(
    val offset: ReminderOffset,
    val triggerAtMillis: Long,
    val upcoming: Boolean,
)

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data object NotFound : DetailUiState
    /** No se pudo leer la cita: la pantalla ofrece "Intentar de nuevo". */
    data object Error : DetailUiState
    data class Content(
        val appointment: Appointment,
        val overdue: Boolean,
        val reminders: List<ReminderRow>,
        val postponeOptions: PostponeOptions,
    ) : DetailUiState
}

sealed interface DetailEvent {
    data object MarkedDone : DetailEvent
    data object Reopened : DetailEvent
    data object Deleted : DetailEvent
    data class Postponed(val previousStartAtMillis: Long, val newStartAtMillis: Long) : DetailEvent
    /** Una acción (hecha, posponer, eliminar…) no se pudo completar. */
    data object Failed : DetailEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentDetailViewModel(
    private val id: Int,
    private val service: AppointmentService,
    now: () -> Long,
    zone: () -> ZoneId,
) : ViewModel() {
    private val deleting = MutableStateFlow(false)

    // Cada cambio de este número vuelve a empezar a leer la cita ("Intentar de nuevo").
    private val attempt = MutableStateFlow(0)

    val uiState: StateFlow<DetailUiState> =
        attempt.flatMapLatest {
            combine(service.observe(id), ticker(now), deleting) { appointment, time, isDeleting ->
                when {
                    appointment == null && isDeleting -> DetailUiState.Loading
                    appointment == null -> DetailUiState.NotFound
                    else -> content(appointment, time, zone())
                }
            }
                .onStart { emit(DetailUiState.Loading) }
                .catch { emit(DetailUiState.Error) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState.Loading)

    private val _event = MutableStateFlow<DetailEvent?>(null)

    /** Algo que acaba de pasar y la pantalla debe atender una sola vez. */
    val event: StateFlow<DetailEvent?> = _event.asStateFlow()

    private val _postponeInThePast = MutableStateFlow(false)

    /** true si la fecha y hora elegidas para posponer ya pasaron. */
    val postponeInThePast: StateFlow<Boolean> = _postponeInThePast.asStateFlow()

    fun eventHandled() {
        _event.value = null
    }

    fun clearPostponeError() {
        _postponeInThePast.value = false
    }

    /** "Intentar de nuevo" después de un error al leer la cita. */
    fun retry() {
        attempt.update { it + 1 }
    }

    fun markDone() {
        viewModelScope.launch {
            safely { service.markDone(id) }
                .onSuccess { if (it) _event.value = DetailEvent.MarkedDone }
                .onFailure { _event.value = DetailEvent.Failed }
        }
    }

    fun reopen() {
        viewModelScope.launch {
            safely { service.reopen(id) }
                .onSuccess { if (it) _event.value = DetailEvent.Reopened }
                .onFailure { _event.value = DetailEvent.Failed }
        }
    }

    fun postpone(newStartAtMillis: Long) {
        viewModelScope.launch {
            safely { service.postpone(id, newStartAtMillis) }
                .onSuccess { result ->
                    when (result) {
                        is PostponeResult.Success -> {
                            _postponeInThePast.value = false
                            _event.value = DetailEvent.Postponed(result.previousStartAtMillis, newStartAtMillis)
                        }
                        PostponeResult.InThePast -> _postponeInThePast.value = true
                        PostponeResult.NotFound -> Unit
                    }
                }
                .onFailure { _event.value = DetailEvent.Failed }
        }
    }

    fun delete() {
        deleting.value = true
        viewModelScope.launch {
            safely { service.delete(id) }
                .onSuccess { _event.value = DetailEvent.Deleted }
                .onFailure {
                    deleting.value = false
                    _event.value = DetailEvent.Failed
                }
        }
    }

    private fun content(appointment: Appointment, nowMillis: Long, zone: ZoneId): DetailUiState.Content {
        val pending = appointment.status == AppointmentStatus.PENDING
        val start = appointment.startAtMillis
        val upcoming = ReminderPlanner.plan(start, nowMillis).map { it.offset }.toSet()
        val reminders = if (!pending) {
            emptyList()
        } else {
            ReminderOffset.entries
                .map { ReminderRow(it, ReminderPlanner.triggerAt(start, it), it in upcoming) }
                .sortedBy { it.triggerAtMillis }
        }
        return DetailUiState.Content(
            appointment = appointment,
            overdue = pending && start < nowMillis,
            reminders = reminders,
            postponeOptions = postponeOptions(start, nowMillis, zone),
        )
    }
}
