package com.puntual.agenda.appointments.controller

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.puntual.agenda.core.di.AppContainer
import com.puntual.agenda.core.navigation.Routes
import java.time.ZoneId

/** Crea los ViewModels de citas con las dependencias del [AppContainer]. */
fun appointmentViewModelFactory(container: AppContainer): ViewModelProvider.Factory {
    val service = container.appointmentService
    val now: () -> Long = System::currentTimeMillis
    val zone: () -> ZoneId = ZoneId::systemDefault
    return viewModelFactory {
        initializer { AppointmentListViewModel(service, now, zone) }
        initializer { MessagesViewModel(service) }
        initializer {
            val handle = createSavedStateHandle()
            AppointmentFormViewModel(handle[Routes.ARG_ID], service, handle, now, zone)
        }
        initializer {
            val handle = createSavedStateHandle()
            AppointmentDetailViewModel(checkNotNull(handle[Routes.ARG_ID]), service, now, zone)
        }
    }
}
