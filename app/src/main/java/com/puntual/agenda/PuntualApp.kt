package com.puntual.agenda

import android.app.Application
import com.puntual.agenda.core.di.AppContainer

/** Se crea una sola vez al arrancar la app y guarda el [AppContainer]. */
class PuntualApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // El canal debe existir antes de mostrar cualquier aviso.
        container.reminderNotifier.ensureChannel()
    }
}
