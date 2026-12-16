package com.puntual.agenda.reminders.entity

/** Un aviso ya calculado: cuál es y en qué momento (epoch ms) debe sonar. */
data class PlannedReminder(
    val offset: ReminderOffset,
    val triggerAtMillis: Long,
)
