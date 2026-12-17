package com.puntual.agenda.reminders.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.util.Log
import com.puntual.agenda.PuntualApp
import com.puntual.agenda.core.di.AppContainer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Ejecuta [block] fuera del hilo principal sin que el sistema cierre el receiver
 * antes de tiempo (`goAsync`). Un error nunca tumba la app: se anota en el registro.
 */
internal fun BroadcastReceiver.launchAsync(context: Context, block: suspend (AppContainer) -> Unit) {
    val container = (context.applicationContext as PuntualApp).container
    val pending = goAsync()
    container.applicationScope.launch {
        try {
            block(container)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Receiver", "No se pudo completar el trabajo del aviso", e)
        } finally {
            pending.finish()
        }
    }
}
