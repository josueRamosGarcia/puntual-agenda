package com.puntual.agenda.appointments.controller

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.puntual.agenda.appointments.service.AppointmentInput
import com.puntual.agenda.appointments.service.AppointmentService
import com.puntual.agenda.appointments.service.SaveResult
import com.puntual.agenda.appointments.service.ValidationErrors
import com.puntual.agenda.core.util.DateFormats
import com.puntual.agenda.core.util.safely
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

enum class FormOutcome { SAVED, NOT_FOUND }

data class AppointmentFormUiState(
    val loading: Boolean,
    val isEditing: Boolean,
    val clients: String = "",
    val date: LocalDate,
    val time: LocalTime,
    val situation: String = "",
    val comments: String = "",
    val errors: ValidationErrors = ValidationErrors(),
    val saving: Boolean = false,
    /** Falló el guardado (no es un error de los datos escritos). */
    val saveFailed: Boolean = false,
    /** No se pudo leer la cita que se quería editar. */
    val loadFailed: Boolean = false,
    val outcome: FormOutcome? = null,
)

/**
 * Formulario para crear o editar una cita. Lo escrito se guarda también en [savedState],
 * así sobrevive aunque Android cierre la app en segundo plano.
 * @param id null para una cita nueva.
 */
class AppointmentFormViewModel(
    private val id: Int?,
    private val service: AppointmentService,
    private val savedState: SavedStateHandle,
    now: () -> Long,
    private val zone: () -> ZoneId,
) : ViewModel() {
    private val _uiState: MutableStateFlow<AppointmentFormUiState>
    val uiState: StateFlow<AppointmentFormUiState>

    init {
        // Por defecto: mañana a las 9:00.
        val tomorrow = DateFormats.toLocal(now(), zone()).toLocalDate().plusDays(1)
        val restored = savedState.contains(KEY_DATE)
        _uiState = MutableStateFlow(
            AppointmentFormUiState(
                loading = id != null && !restored,
                isEditing = id != null,
                clients = savedState[KEY_CLIENTS] ?: "",
                date = savedState.get<Long>(KEY_DATE)?.let(LocalDate::ofEpochDay) ?: tomorrow,
                time = savedState.get<Int>(KEY_TIME)?.let { LocalTime.ofSecondOfDay(it.toLong()) }
                    ?: LocalTime.of(9, 0),
                situation = savedState[KEY_SITUATION] ?: "",
                comments = savedState[KEY_COMMENTS] ?: "",
            ),
        )
        uiState = _uiState.asStateFlow()
        if (id != null && !restored) load(id)
    }

    private fun load(id: Int) {
        viewModelScope.launch {
            val appointment = safely { service.observe(id).first() }.getOrElse {
                _uiState.update { it.copy(loading = false, loadFailed = true) }
                return@launch
            }
            if (appointment == null) {
                _uiState.update { it.copy(outcome = FormOutcome.NOT_FOUND) }
                return@launch
            }
            val start = DateFormats.toLocal(appointment.startAtMillis, zone())
            savedState[KEY_ORIGINAL_START] = appointment.startAtMillis
            change {
                it.copy(
                    loading = false,
                    clients = appointment.clients,
                    date = start.toLocalDate(),
                    time = start.toLocalTime(),
                    situation = appointment.situation,
                    comments = appointment.comments,
                )
            }
        }
    }

    fun onClientsChange(value: String) =
        change { it.copy(clients = value, errors = it.errors.copy(clients = null)) }

    fun onDateChange(value: LocalDate) =
        change { it.copy(date = value, errors = it.errors.copy(start = null)) }

    fun onTimeChange(value: LocalTime) =
        change { it.copy(time = value, errors = it.errors.copy(start = null)) }

    fun onSituationChange(value: String) = change { it.copy(situation = value) }

    fun onCommentsChange(value: String) = change { it.copy(comments = value) }

    fun save() {
        val state = _uiState.value
        // Ignora toques repetidos en "Guardar" para no crear la cita dos veces.
        if (state.loading || state.saving || state.outcome != null) return
        _uiState.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val input = AppointmentInput(state.clients, startAtMillis(state), state.situation, state.comments)
            val result = safely { if (id == null) service.create(input) else service.update(id, input) }
                .getOrElse {
                    _uiState.update { it.copy(saving = false, saveFailed = true) }
                    return@launch
                }
            _uiState.update {
                when (result) {
                    is SaveResult.Success -> it.copy(outcome = FormOutcome.SAVED)
                    is SaveResult.Invalid -> it.copy(saving = false, errors = result.errors)
                    SaveResult.NotFound -> it.copy(outcome = FormOutcome.NOT_FOUND)
                }
            }
        }
    }

    private fun startAtMillis(state: AppointmentFormUiState): Long {
        // Si no se tocaron la fecha ni la hora, se conserva el instante exacto original.
        val original = savedState.get<Long>(KEY_ORIGINAL_START)
        if (original != null) {
            val local = DateFormats.toLocal(original, zone())
            if (local == state.date.atTime(state.time)) return original
        }
        return DateFormats.toMillis(state.date, state.time, zone())
    }

    private fun change(transform: (AppointmentFormUiState) -> AppointmentFormUiState) {
        // Al escribir de nuevo, el aviso de "no se pudo guardar" ya no corresponde.
        _uiState.update { transform(it).copy(saveFailed = false) }
        val state = _uiState.value
        savedState[KEY_CLIENTS] = state.clients
        savedState[KEY_DATE] = state.date.toEpochDay()
        savedState[KEY_TIME] = state.time.toSecondOfDay()
        savedState[KEY_SITUATION] = state.situation
        savedState[KEY_COMMENTS] = state.comments
    }

    private companion object {
        const val KEY_CLIENTS = "form_clients"
        const val KEY_DATE = "form_date"
        const val KEY_TIME = "form_time"
        const val KEY_SITUATION = "form_situation"
        const val KEY_COMMENTS = "form_comments"
        const val KEY_ORIGINAL_START = "form_original_start"
    }
}
