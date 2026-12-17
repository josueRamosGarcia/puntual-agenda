package com.puntual.agenda.settings.controller

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.puntual.agenda.core.di.AppContainer

/** Crea el [SettingsViewModel] con las dependencias del [AppContainer]. */
fun settingsViewModelFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        SettingsViewModel(container.permissionsStatusService, container.reminderNotifier::showTest)
    }
}
