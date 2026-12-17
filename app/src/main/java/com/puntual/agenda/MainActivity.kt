package com.puntual.agenda

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.launch
import com.puntual.agenda.core.navigation.PuntualNavHost
import com.puntual.agenda.core.ui.theme.PuntualTheme
import com.puntual.agenda.reminders.service.ReminderIntents

/** Única Activity de la app: solo aplica el tema y muestra la navegación. */
class MainActivity : ComponentActivity() {
    /** Cita que hay que abrir porque la persona tocó una notificación. */
    private val appointmentToOpen = mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Al rotar la pantalla no se vuelve a abrir la cita: solo la primera vez.
        if (savedInstanceState == null) readAppointmentToOpen(intent)
        // La app siempre es clara, así que los iconos del sistema van oscuros.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            PuntualTheme {
                PuntualNavHost(
                    appointmentToOpen = appointmentToOpen.value,
                    onAppointmentOpened = { appointmentToOpen.value = null },
                )
            }
        }
    }

    /** La app ya estaba abierta y se toca otra notificación (por eso es `singleTop`). */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readAppointmentToOpen(intent)
    }

    override fun onStart() {
        super.onStart()
        // Red de seguridad: vuelve a programar los avisos cada vez que se abre la app.
        // Es seguro repetirlo y recoge, por ejemplo, un permiso recién concedido.
        val container = (application as PuntualApp).container
        container.applicationScope.launch {
            try {
                container.appointmentService.rescheduleAllReminders()
            } catch (e: Exception) {
                Log.e("MainActivity", "No se pudieron reprogramar los avisos", e)
            }
        }
    }

    private fun readAppointmentToOpen(intent: Intent?) {
        val id = intent?.getIntExtra(ReminderIntents.EXTRA_APPOINTMENT_ID, ReminderIntents.NONE)
        if (id != null && id != ReminderIntents.NONE) {
            appointmentToOpen.value = id
            intent.removeExtra(ReminderIntents.EXTRA_APPOINTMENT_ID)
        }
    }
}
