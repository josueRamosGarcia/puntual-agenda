package com.puntual.agenda.reminders.entity

/** Lo mínimo que los recordatorios necesitan saber de una cita. */
data class ReminderTarget(
    val id: Int,
    val clients: String,
    val startAtMillis: Long,
    val situation: String,
)
