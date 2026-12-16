package com.puntual.agenda.appointments.controller

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Emite la hora actual y la repite cada poco, para que "Vencida" aparezca sola. */
internal fun ticker(now: () -> Long, periodMillis: Long = 15_000): Flow<Long> = flow {
    while (true) {
        emit(now())
        delay(periodMillis)
    }
}
