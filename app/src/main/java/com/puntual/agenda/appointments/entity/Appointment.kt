package com.puntual.agenda.appointments.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Una cita de trabajo. Cada instancia es una fila de la tabla `appointments`. */
@Entity(tableName = "appointments")
data class Appointment(
    /** Con 0, Room asigna un id nuevo al insertar. */
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clients: String,
    /** Fecha y hora de la cita, en milisegundos desde epoch (UTC). */
    val startAtMillis: Long,
    val situation: String = "",
    val comments: String = "",
    val status: AppointmentStatus = AppointmentStatus.PENDING,
    val postponedCount: Int = 0,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    /** Solo tiene valor cuando la cita está hecha. */
    val completedAtMillis: Long? = null,
)
