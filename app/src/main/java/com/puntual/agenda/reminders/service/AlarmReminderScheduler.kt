package com.puntual.agenda.reminders.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.puntual.agenda.reminders.entity.PlannedReminder
import com.puntual.agenda.reminders.entity.ReminderOffset
import com.puntual.agenda.reminders.entity.ReminderTarget
import com.puntual.agenda.reminders.receiver.ReminderReceiver

/**
 * Programa los avisos con [AlarmManager]. Cada aviso es una alarma con su propio
 * código ([requestCode]), así que se puede cancelar sin guardar nada más.
 */
class AlarmReminderScheduler(
    private val context: Context,
    private val now: () -> Long,
) : ReminderScheduler {
    private val alarmManager: AlarmManager = context.getSystemService(AlarmManager::class.java)

    /** Primero borra lo programado, así llamar varias veces da siempre el mismo resultado. */
    override fun schedule(target: ReminderTarget) {
        cancel(target.id)
        ReminderPlanner.plan(target.startAtMillis, now()).forEach { setAlarm(target.id, it) }
    }

    /** Cancela los 5 avisos posibles de la cita, tenga alarma programada o no. */
    override fun cancel(appointmentId: Int) {
        ReminderOffset.entries.forEach { offset ->
            // NO_CREATE: solo devuelve algo si esa alarma existe; no crea una nueva.
            pendingIntent(appointmentId, offset, PendingIntent.FLAG_NO_CREATE)?.let {
                alarmManager.cancel(it)
                it.cancel()
            }
        }
    }

    override fun rescheduleAll(targets: List<ReminderTarget>) {
        targets.forEach(::schedule)
    }

    private fun setAlarm(appointmentId: Int, reminder: PlannedReminder) {
        val intent = pendingIntent(appointmentId, reminder.offset, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        if (canScheduleExact()) {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.triggerAtMillis, intent)
                return
            } catch (e: SecurityException) {
                // Quitaron el permiso justo ahora: se usa el respaldo aproximado.
                Log.w(TAG, "Sin permiso de alarmas exactas; se usa aviso aproximado", e)
            }
        }
        // Respaldo: puede llegar con unos minutos de retraso, pero llega.
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.triggerAtMillis, intent)
    }

    private fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    private fun pendingIntent(appointmentId: Int, offset: ReminderOffset, flag: Int): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java)
            .putExtra(ReminderIntents.EXTRA_APPOINTMENT_ID, appointmentId)
            .putExtra(ReminderIntents.EXTRA_OFFSET_INDEX, offset.index)
        return PendingIntent.getBroadcast(
            context,
            requestCode(appointmentId, offset),
            intent,
            flag or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        const val TAG = "AlarmReminderScheduler"
    }
}
