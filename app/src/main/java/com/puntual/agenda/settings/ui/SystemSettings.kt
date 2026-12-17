package com.puntual.agenda.settings.ui

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.net.toUri

/** Abre los ajustes de notificaciones de Puntual. */
internal fun Context.openNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    startOrElse(intent, ::openAppDetails)
}

/** Android 12 y 12L: pantalla "Alarmas y recordatorios" de Puntual. Solo se llama en esas versiones. */
@SuppressLint("InlinedApi")
internal fun Context.openExactAlarmSettings() {
    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:$packageName".toUri())
    startOrElse(intent, ::openAppDetails)
}

/** Pantalla de "Optimización de batería". No pide el permiso directo: solo abre la lista. */
internal fun Context.openBatterySettings() {
    startOrElse(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS), ::openAppDetails)
}

/** Detalles de Puntual en los ajustes del teléfono. */
internal fun Context.openAppDetails() {
    startOrElse(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri()), null)
}

/** Algunos teléfonos no tienen todas las pantallas: si falla, se usa el respaldo en lugar de cerrar la app. */
private fun Context.startOrElse(intent: Intent, fallback: (() -> Unit)?) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        fallback?.invoke()
    }
}
