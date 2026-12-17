package com.puntual.agenda.appointments.service

import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.entity.AppointmentStatus
import com.puntual.agenda.appointments.repository.AppointmentRepository
import com.puntual.agenda.core.util.safely
import com.puntual.agenda.reminders.service.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Resultado de crear o editar una cita. */
sealed interface SaveResult {
    data class Success(val id: Int) : SaveResult
    data class Invalid(val errors: ValidationErrors) : SaveResult
    data object NotFound : SaveResult
}

/** Resultado de posponer una cita. */
sealed interface PostponeResult {
    data class Success(val previousStartAtMillis: Long) : PostponeResult
    data object InThePast : PostponeResult
    data object NotFound : PostponeResult
}

/**
 * Reglas de negocio de las citas. Cada cambio de fecha o de estado
 * programa o cancela los avisos correspondientes.
 */
class AppointmentService(
    private val repository: AppointmentRepository,
    private val scheduler: ReminderScheduler,
    private val now: () -> Long,
) {
    // Evita que dos cambios simultáneos lean la misma cita y uno pise al otro.
    private val mutex = Mutex()

    fun observePending(): Flow<List<Appointment>> = repository.observePending()

    fun observeDone(): Flow<List<Appointment>> = repository.observeDone()

    fun observe(id: Int): Flow<Appointment?> = repository.observeById(id)

    suspend fun create(input: AppointmentInput): SaveResult = mutex.withLock {
        val time = now()
        val errors = AppointmentValidator.validate(input, time)
        if (!errors.isValid) return SaveResult.Invalid(errors)

        val appointment = Appointment(
            clients = input.clients.trim(),
            startAtMillis = checkNotNull(input.startAtMillis),
            situation = input.situation.trim(),
            comments = input.comments.trim(),
            createdAtMillis = time,
            updatedAtMillis = time,
        )
        val id = repository.insert(appointment).toInt()
        syncReminders(appointment.copy(id = id))
        SaveResult.Success(id)
    }

    suspend fun update(id: Int, input: AppointmentInput): SaveResult = mutex.withLock {
        val current = repository.getById(id) ?: return SaveResult.NotFound
        val time = now()
        val errors = AppointmentValidator.validate(input, time, current.startAtMillis)
        if (!errors.isValid) return SaveResult.Invalid(errors)

        save(
            current.copy(
                clients = input.clients.trim(),
                startAtMillis = checkNotNull(input.startAtMillis),
                situation = input.situation.trim(),
                comments = input.comments.trim(),
                updatedAtMillis = time,
            ),
        )
        SaveResult.Success(id)
    }

    /** Devuelve false si la cita no existe o ya estaba hecha. */
    suspend fun markDone(id: Int): Boolean = mutex.withLock {
        val current = repository.getById(id)
        if (current?.status != AppointmentStatus.PENDING) return false
        val time = now()
        save(
            current.copy(
                status = AppointmentStatus.DONE,
                completedAtMillis = time,
                updatedAtMillis = time,
            ),
        )
        true
    }

    /** Devuelve false si la cita no existe o ya estaba pendiente. */
    suspend fun reopen(id: Int): Boolean = mutex.withLock {
        val current = repository.getById(id)
        if (current?.status != AppointmentStatus.DONE) return false
        save(
            current.copy(
                status = AppointmentStatus.PENDING,
                completedAtMillis = null,
                updatedAtMillis = now(),
            ),
        )
        true
    }

    suspend fun postpone(id: Int, newStartAtMillis: Long): PostponeResult = mutex.withLock {
        val current = repository.getById(id)
        if (current?.status != AppointmentStatus.PENDING) return PostponeResult.NotFound
        val time = now()
        if (newStartAtMillis <= time) return PostponeResult.InThePast
        save(
            current.copy(
                startAtMillis = newStartAtMillis,
                postponedCount = current.postponedCount + 1,
                updatedAtMillis = time,
            ),
        )
        PostponeResult.Success(previousStartAtMillis = current.startAtMillis)
    }

    /**
     * Deshace un "posponer": devuelve la cita a su fecha anterior (aunque ya haya pasado).
     * No hace nada si la cita cambió después de posponerla.
     */
    suspend fun undoPostpone(
        id: Int,
        previousStartAtMillis: Long,
        postponedToMillis: Long,
    ): Boolean = mutex.withLock {
        val current = repository.getById(id)
        if (current?.status != AppointmentStatus.PENDING) return false
        if (current.startAtMillis != postponedToMillis) return false
        save(
            current.copy(
                startAtMillis = previousStartAtMillis,
                postponedCount = (current.postponedCount - 1).coerceAtLeast(0),
                updatedAtMillis = now(),
            ),
        )
        true
    }

    suspend fun delete(id: Int): Unit = mutex.withLock {
        repository.deleteById(id)
        safely { scheduler.cancel(id) }
    }

    suspend fun rescheduleAllReminders(): Unit = mutex.withLock {
        scheduler.rescheduleAll(repository.getPendingList().map { it.toReminderTarget() })
    }

    private suspend fun save(appointment: Appointment) {
        repository.update(appointment)
        syncReminders(appointment)
    }

    /**
     * Una cita pendiente tiene avisos; una hecha, no.
     * Si el sistema falla al programar, la cita ya quedó guardada: no se muestra un error
     * y los avisos se vuelven a programar al abrir la app ([rescheduleAllReminders]).
     */
    private fun syncReminders(appointment: Appointment) {
        safely {
            when (appointment.status) {
                AppointmentStatus.PENDING -> scheduler.schedule(appointment.toReminderTarget())
                AppointmentStatus.DONE -> scheduler.cancel(appointment.id)
            }
        }
    }
}
