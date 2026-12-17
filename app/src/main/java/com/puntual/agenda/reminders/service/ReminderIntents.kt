package com.puntual.agenda.reminders.service

/** Nombres de los datos que viajan en los Intent de los avisos. */
object ReminderIntents {
    const val EXTRA_APPOINTMENT_ID = "appointmentId"
    const val EXTRA_OFFSET_INDEX = "offsetIndex"

    /** Valor cuando el Intent no trae el dato. */
    const val NONE = -1
}
