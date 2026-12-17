package com.puntual.agenda.reminders.receiver

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Vuelve a programar todos los avisos cuando las alarmas pudieron perderse:
 * al encender el teléfono, al actualizar la app, al cambiar la hora o la zona
 * horaria, y cuando el permiso de alarmas exactas cambia.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in ACTIONS) return

        launchAsync(context) { container ->
            container.reminderScheduler.rescheduleAll(container.reminderAppointmentSource.allPending())
        }
    }

    private companion object {
        // En Android 10 y 11 esa acción (API 31) nunca llega; el texto se copia al compilar y no falla.
        @SuppressLint("InlinedApi")
        val ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
        )
    }
}
