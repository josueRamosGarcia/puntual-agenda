package com.puntual.agenda

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.puntual.agenda.core.navigation.PuntualNavHost
import com.puntual.agenda.core.ui.theme.PuntualTheme

/** Única Activity de la app: solo aplica el tema y muestra la navegación. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app siempre es clara, así que los iconos del sistema van oscuros.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            PuntualTheme {
                PuntualNavHost()
            }
        }
    }
}
