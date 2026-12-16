package com.puntual.agenda.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.repository.local.AppointmentDao

/**
 * Base de datos local de la app. Si cambia el esquema, hay que subir la versión
 * y escribir una migración (nunca borrar las citas del usuario).
 */
@Database(entities = [Appointment::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appointmentDao(): AppointmentDao

    companion object {
        /** Debe llamarse una sola vez, desde AppContainer. */
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "puntual.db",
            ).build()
    }
}
