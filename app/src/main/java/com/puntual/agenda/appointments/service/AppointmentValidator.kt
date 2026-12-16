package com.puntual.agenda.appointments.service

/** Lo que la persona escribió en el formulario de una cita. */
data class AppointmentInput(
    val clients: String,
    val startAtMillis: Long?,
    val situation: String = "",
    val comments: String = "",
)

enum class ClientsError { EMPTY }

enum class StartError { MISSING, IN_THE_PAST }

/** Errores por campo. Un campo en null está bien. */
data class ValidationErrors(
    val clients: ClientsError? = null,
    val start: StartError? = null,
) {
    val isValid: Boolean get() = clients == null && start == null
}

/** Revisa los datos de una cita antes de guardarla. No lanza excepciones. */
object AppointmentValidator {
    /**
     * @param originalStartAtMillis fecha que ya tenía la cita al editarla, o null si es nueva.
     * Una fecha pasada solo se acepta si es esa misma (se puede editar una cita vencida).
     */
    fun validate(
        input: AppointmentInput,
        nowMillis: Long,
        originalStartAtMillis: Long? = null,
    ): ValidationErrors {
        val start = input.startAtMillis
        return ValidationErrors(
            clients = if (input.clients.isBlank()) ClientsError.EMPTY else null,
            start = when {
                start == null -> StartError.MISSING
                start == originalStartAtMillis -> null
                start <= nowMillis -> StartError.IN_THE_PAST
                else -> null
            },
        )
    }
}
