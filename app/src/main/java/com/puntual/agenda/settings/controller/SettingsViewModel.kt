package com.puntual.agenda.settings.controller

import androidx.lifecycle.ViewModel
import com.puntual.agenda.core.util.safely
import com.puntual.agenda.settings.service.PermissionsStatus
import com.puntual.agenda.settings.service.PermissionsStatusService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Resultado de tocar "Probar notificación ahora". */
enum class TestResult { SHOWN, BLOCKED }

data class SettingsUiState(
    val status: PermissionsStatus,
    /** Hay que mostrar la explicación antes de pedir el permiso (primera vez en Android 13+). */
    val showNotificationExplanation: Boolean,
    val testResult: TestResult? = null,
)

/**
 * Estado de los permisos. Lo usan la pantalla "Ajustes", el aviso de la pantalla "Citas"
 * y la explicación de la primera vez, por eso vive mientras la app esté abierta.
 */
class SettingsViewModel(
    private val permissions: PermissionsStatusService,
    private val sendTestNotification: () -> Boolean,
) : ViewModel() {
    private val _uiState = MutableStateFlow(read(permissions.status()))
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    /** Vuelve a leer los permisos (por ejemplo, al volver de los ajustes del teléfono). */
    fun refresh() {
        _uiState.update { read(permissions.status(), it.testResult) }
    }

    /** La persona tocó "Continuar" en la explicación. Justo después la pantalla lanza el diálogo del sistema. */
    fun explanationAccepted() {
        permissions.markNotificationsExplained()
        refresh()
    }

    /** La persona tocó "Ahora no": no se insiste, pero la pantalla "Citas" mostrará el aviso. */
    fun explanationDismissed() {
        permissions.markNotificationsExplained()
        refresh()
    }

    /** Se lanzó el diálogo del sistema (desde "Activar" o desde el aviso). */
    fun permissionRequested() {
        permissions.markNotificationPermissionAsked()
        refresh()
    }

    fun sendTest() {
        val shown = safely { sendTestNotification() }.getOrDefault(false)
        val result = if (shown) TestResult.SHOWN else TestResult.BLOCKED
        _uiState.update { it.copy(testResult = result) }
    }

    private fun read(status: PermissionsStatus, testResult: TestResult? = null) = SettingsUiState(
        status = status,
        showNotificationExplanation = status.needsRuntimeNotificationPermission &&
            !status.notificationsEnabled &&
            !status.notificationsExplained,
        testResult = testResult,
    )
}
