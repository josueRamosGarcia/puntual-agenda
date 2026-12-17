package com.puntual.agenda.reminders.service

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.puntual.agenda.R
import com.puntual.agenda.reminders.entity.ReminderOffset
import com.puntual.agenda.reminders.entity.ReminderTarget
import java.time.ZoneId

/**
 * Crea el canal de avisos y muestra las notificaciones.
 * [openActivity] es la pantalla que se abre al tocar una notificación.
 */
class ReminderNotifier(
    private val context: Context,
    private val openActivity: Class<*>,
    private val now: () -> Long,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) {
    private val manager = NotificationManagerCompat.from(context)

    /** Crea el canal "Recordatorios de citas" (importancia alta, con sonido y vibración). Se puede repetir. */
    fun ensureChannel() {
        val sound = Settings.System.DEFAULT_NOTIFICATION_URI
        val audio = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val channel = NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_HIGH)
            .setName(context.getString(R.string.channel_name))
            .setDescription(context.getString(R.string.channel_description))
            .setSound(sound, audio)
            .setVibrationEnabled(true)
            .build()
        manager.createNotificationChannel(channel)
    }

    /** Muestra el aviso de [offset] para [target]. Devuelve false si el teléfono no lo permite. */
    fun show(target: ReminderTarget, offset: ReminderOffset): Boolean {
        val whenText = whenText(target.startAtMillis)
        val lines = buildList {
            add(target.clients)
            add(whenText)
            if (target.situation.isNotBlank()) {
                add(context.getString(R.string.notification_situation, target.situation))
            }
        }
        val id = requestCode(target.id, offset)
        val notification = baseBuilder(
            title = context.getString(ReminderMessages.titleRes(offset)),
            summary = context.getString(R.string.notification_summary, target.clients, whenText),
            bigText = lines.joinToString("\n"),
            contentIntent = openIntent(id, target.id),
        ).build()
        return notify(id, notification)
    }

    /** Muestra un aviso de ejemplo para que la persona compruebe sonido y visibilidad. */
    fun showTest(): Boolean {
        val text = context.getString(R.string.notification_test_text)
        val notification = baseBuilder(
            title = context.getString(R.string.notification_test_title),
            summary = text,
            bigText = text,
            contentIntent = openIntent(TEST_NOTIFICATION_ID, appointmentId = null),
        ).build()
        return notify(TEST_NOTIFICATION_ID, notification)
    }

    private fun baseBuilder(
        title: String,
        summary: String,
        bigText: String,
        contentIntent: PendingIntent,
    ): NotificationCompat.Builder =
        NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_bell)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setContentTitle(title)
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)

    /** Al tocar la notificación se abre la app; si trae [appointmentId], va a su detalle. */
    private fun openIntent(requestCode: Int, appointmentId: Int?): PendingIntent {
        val intent = Intent(context, openActivity).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (appointmentId != null) putExtra(ReminderIntents.EXTRA_APPOINTMENT_ID, appointmentId)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun notify(id: Int, notification: Notification): Boolean {
        val noPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (noPermission || !manager.areNotificationsEnabled()) return false
        ensureChannel()
        manager.notify(id, notification)
        return true
    }

    /** "hoy 4:30 p. m.", "mañana 9:00 a. m." o "martes 16 de diciembre, 9:00 a. m.". */
    private fun whenText(startAtMillis: Long): String {
        val start = ReminderMessages.describeStart(
            startAtMillis, now(), zone(), DateFormat.is24HourFormat(context),
        )
        return when (start.day) {
            ReminderDay.TODAY -> context.getString(R.string.notification_when_today, start.timeText)
            ReminderDay.TOMORROW -> context.getString(R.string.notification_when_tomorrow, start.timeText)
            ReminderDay.OTHER -> context.getString(R.string.notification_when_other, start.dateText, start.timeText)
        }
    }

    companion object {
        const val CHANNEL_ID = "appointment_reminders"

        /** Id de la notificación de prueba; ninguna cita real puede tener este código. */
        private const val TEST_NOTIFICATION_ID = Int.MAX_VALUE
    }
}
