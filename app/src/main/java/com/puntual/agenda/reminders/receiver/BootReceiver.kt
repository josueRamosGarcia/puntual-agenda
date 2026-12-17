package com.puntual.agenda.reminders.receiver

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
        val ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
        )
    }
}
