package com.puntual.agenda.settings.service

/** Cómo están los permisos que Puntual necesita para avisar a tiempo. */
data class PermissionsStatus(
    /** Los avisos se pueden mostrar (permiso concedido y canal no bloqueado). */
    val notificationsEnabled: Boolean,
    /** true en Android 13 o más: ahí el permiso de notificaciones se pide con un diálogo del sistema. */
    val needsRuntimeNotificationPermission: Boolean,
    /** Ya se le explicó a la persona para qué sirve el permiso (o dijo "Ahora no"). */
    val notificationsExplained: Boolean,
    /** Ya se lanzó el diálogo del sistema al menos una vez. */
    val notificationPermissionAsked: Boolean,
    /** Los avisos llegan a la hora exacta (si no, llegan aproximados). */
    val exactAlarmsAllowed: Boolean,
    val ignoringBatteryOptimizations: Boolean,
    val versionName: String,
)

/** Consulta el estado de los permisos y recuerda qué se le ha explicado a la persona. */
interface PermissionsStatusService {
    fun status(): PermissionsStatus

    fun markNotificationsExplained()

    fun markNotificationPermissionAsked()
}
