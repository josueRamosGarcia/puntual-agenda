package com.puntual.agenda.settings.service

import android.app.AlarmManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit
import com.puntual.agenda.reminders.service.ReminderNotifier

/** Implementación real: pregunta al sistema Android y guarda dos banderas en SharedPreferences. */
class AndroidPermissionsStatusService(private val context: Context) : PermissionsStatusService {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun status(): PermissionsStatus = PermissionsStatus(
        notificationsEnabled = notificationsEnabled(),
        needsRuntimeNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        notificationsExplained = prefs.getBoolean(KEY_EXPLAINED, false),
        notificationPermissionAsked = prefs.getBoolean(KEY_ASKED, false),
        exactAlarmsAllowed = exactAlarmsAllowed(),
        ignoringBatteryOptimizations = context.getSystemService(PowerManager::class.java)
            .isIgnoringBatteryOptimizations(context.packageName),
        versionName = versionName(),
    )

    override fun markNotificationsExplained() {
        prefs.edit { putBoolean(KEY_EXPLAINED, true) }
    }

    override fun markNotificationPermissionAsked() {
        prefs.edit { putBoolean(KEY_ASKED, true) }
    }

    /** Permiso concedido y notificaciones de la app encendidas, y el canal de avisos no apagado. */
    private fun notificationsEnabled(): Boolean {
        val manager = NotificationManagerCompat.from(context)
        val channel = manager.getNotificationChannelCompat(ReminderNotifier.CHANNEL_ID)
        val channelOff = channel?.importance == NotificationManagerCompat.IMPORTANCE_NONE
        return manager.areNotificationsEnabled() && !channelOff
    }

    private fun exactAlarmsAllowed(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    private fun versionName(): String = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    } catch (e: Exception) {
        ""
    }

    private companion object {
        const val PREFS_NAME = "puntual_permissions"
        const val KEY_EXPLAINED = "notifications_explained"
        const val KEY_ASKED = "notification_permission_asked"
    }
}
