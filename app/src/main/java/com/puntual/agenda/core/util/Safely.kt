package com.puntual.agenda.core.util

import kotlin.coroutines.cancellation.CancellationException

/**
 * Ejecuta [block] y devuelve su resultado. Si algo falla (por ejemplo la base de datos),
 * devuelve el error en vez de cerrar la app. La cancelación de corrutinas sí se deja pasar,
 * porque es la forma normal de que una pantalla deje de trabajar.
 */
inline fun <T> safely(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
