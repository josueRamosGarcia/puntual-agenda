package com.puntual.agenda.core.di

import android.content.Context
import com.puntual.agenda.MainActivity
import com.puntual.agenda.appointments.repository.AppointmentRepository
import com.puntual.agenda.appointments.repository.local.RoomAppointmentRepository
import com.puntual.agenda.appointments.service.AppointmentReminderSource
import com.puntual.agenda.appointments.service.AppointmentService
import com.puntual.agenda.core.database.AppDatabase
import com.puntual.agenda.reminders.service.AlarmReminderScheduler
import com.puntual.agenda.reminders.service.ReminderAppointmentSource
import com.puntual.agenda.reminders.service.ReminderNotifier
import com.puntual.agenda.reminders.service.ReminderScheduler
import com.puntual.agenda.settings.service.AndroidPermissionsStatusService
import com.puntual.agenda.settings.service.PermissionsStatusService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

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

    /** Trabajo que debe seguir aunque se cierre una pantalla (por ejemplo, los receivers). */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val reminderScheduler: ReminderScheduler by lazy {
        AlarmReminderScheduler(appContext, System::currentTimeMillis)
    }

    val reminderNotifier: ReminderNotifier by lazy {
        ReminderNotifier(appContext, MainActivity::class.java, System::currentTimeMillis)
    }

    val reminderAppointmentSource: ReminderAppointmentSource by lazy {
        AppointmentReminderSource(appointmentRepository)
    }

    val permissionsStatusService: PermissionsStatusService by lazy {
        AndroidPermissionsStatusService(appContext)
    }

    val appointmentService: AppointmentService by lazy {
        AppointmentService(appointmentRepository, reminderScheduler, System::currentTimeMillis)
    }
}
