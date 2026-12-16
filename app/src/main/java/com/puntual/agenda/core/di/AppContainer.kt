package com.puntual.agenda.core.di

import android.content.Context
import com.puntual.agenda.appointments.repository.AppointmentRepository
import com.puntual.agenda.appointments.repository.local.RoomAppointmentRepository
import com.puntual.agenda.core.database.AppDatabase

/**
 * Inyección manual de dependencias: aquí se crean y se conectan
 * las piezas que comparte toda la app.
 */
class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext

    // Una sola instancia de la base de datos, creada la primera vez que se usa.
    private val database: AppDatabase by lazy { AppDatabase.create(appContext) }

    val appointmentRepository: AppointmentRepository by lazy {
        RoomAppointmentRepository(database)
    }
}
