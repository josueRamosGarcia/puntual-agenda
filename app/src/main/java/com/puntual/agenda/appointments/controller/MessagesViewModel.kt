package com.puntual.agenda.appointments.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.puntual.agenda.appointments.service.AppointmentService
import com.puntual.agenda.core.util.safely
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Mensaje breve de confirmación. Algunos se pueden deshacer. */
sealed class UiMessage {
    class Saved : UiMessage()
    class Deleted : UiMessage()
    class Reopened : UiMessage()
    class MarkedDone(val id: Int) : UiMessage()
    class Postponed(val id: Int, val previousStartAtMillis: Long, val newStartAtMillis: Long) : UiMessage()
    /** Algo no se pudo completar (por ejemplo, un fallo al leer o guardar). */
    class Failed : UiMessage()
}

/**
 * Guarda el mensaje que se está mostrando. Vive con la Activity (no con una pantalla),
 * así "Deshacer" funciona aunque ya hayamos vuelto a la lista.
 *
 * Los mensajes no son `data class` a propósito: dos "Cita guardada" seguidos deben ser distintos.
 */
class MessagesViewModel(private val service: AppointmentService) : ViewModel() {
    private val _message = MutableStateFlow<UiMessage?>(null)
    val message: StateFlow<UiMessage?> = _message.asStateFlow()

    fun show(message: UiMessage) {
        _message.value = message
    }

    fun dismiss(message: UiMessage) {
        _message.compareAndSet(message, null)
    }

    /** "Volver a pendiente" desde la lista de hechas. */
    fun reopen(id: Int) {
        viewModelScope.launch {
            safely { service.reopen(id) }
                .onSuccess { if (it) show(UiMessage.Reopened()) }
                .onFailure { show(UiMessage.Failed()) }
        }
    }

    fun undo(message: UiMessage) {
        viewModelScope.launch {
            safely {
                when (message) {
                    is UiMessage.MarkedDone -> service.reopen(message.id)
                    is UiMessage.Postponed ->
                        service.undoPostpone(message.id, message.previousStartAtMillis, message.newStartAtMillis)
                    else -> Unit
                }
            }.onFailure { show(UiMessage.Failed()) }
        }
    }
}
