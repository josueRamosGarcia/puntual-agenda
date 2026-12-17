package com.puntual.agenda.reminders.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.puntual.agenda.reminders.entity.ReminderOffset
import com.puntual.agenda.reminders.service.ReminderIntents

/**
 * Recibe la alarma de un aviso. Busca la cita y, solo si sigue pendiente,
 * muestra la notificación. Si ya no existe o está hecha, no muestra nada.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(ReminderIntents.EXTRA_APPOINTMENT_ID, ReminderIntents.NONE)
        val offset = ReminderOffset.fromIndex(intent.getIntExtra(ReminderIntents.EXTRA_OFFSET_INDEX, ReminderIntents.NONE))
        if (id == ReminderIntents.NONE || offset == null) return

        launchAsync(context) { container ->
            val target = container.reminderAppointmentSource.findById(id) ?: return@launchAsync
            container.reminderNotifier.show(target, offset)
        }
    }
}
