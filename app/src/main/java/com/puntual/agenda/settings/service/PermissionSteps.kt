package com.puntual.agenda.settings.service

/** Qué hacer cuando la persona toca "Activar" en las notificaciones. */
enum class NotificationStep { REQUEST_PERMISSION, OPEN_SETTINGS }

/** Qué hacer cuando la persona toca "Activar" en los avisos puntuales. */
enum class ExactAlarmStep { OPEN_EXACT_ALARM_SETTINGS, OPEN_APP_SETTINGS }

private const val ANDROID_12 = 31
private const val ANDROID_13 = 33

/**
 * En Android 13+ se puede pedir el permiso con el diálogo del sistema, pero Android
 * deja de mostrarlo cuando se rechaza dos veces. Entonces solo queda abrir los ajustes.
 *
 * @param permissionAsked ya se lanzó el diálogo del sistema alguna vez.
 * @param shouldShowRationale lo que responde Android: true si todavía puede volver a preguntar tras un "No".
 */
fun notificationStep(sdkInt: Int, permissionAsked: Boolean, shouldShowRationale: Boolean): NotificationStep =
    if (sdkInt >= ANDROID_13 && (!permissionAsked || shouldShowRationale)) {
        NotificationStep.REQUEST_PERMISSION
    } else {
        NotificationStep.OPEN_SETTINGS
    }

/**
 * Solo en Android 12 y 12L el permiso de alarmas exactas lo concede la persona en una
 * pantalla propia. En las demás versiones se llega a través de los detalles de la app.
 */
fun exactAlarmStep(sdkInt: Int): ExactAlarmStep =
    if (sdkInt in ANDROID_12 until ANDROID_13) {
        ExactAlarmStep.OPEN_EXACT_ALARM_SETTINGS
    } else {
        ExactAlarmStep.OPEN_APP_SETTINGS
    }
