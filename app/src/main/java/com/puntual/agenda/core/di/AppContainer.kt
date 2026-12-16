package com.puntual.agenda.core.di

import android.content.Context

/**
 * Inyección manual de dependencias: aquí se crean y se conectan
 * las piezas que comparte toda la app.
 */
class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
}
