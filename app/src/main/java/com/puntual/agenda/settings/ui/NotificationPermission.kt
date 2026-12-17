package com.puntual.agenda.settings.ui

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puntual.agenda.R
import com.puntual.agenda.core.ui.components.BigButtonStyle
import com.puntual.agenda.core.ui.components.ConfirmDialog
import com.puntual.agenda.settings.controller.SettingsViewModel
import com.puntual.agenda.settings.service.NotificationStep
import com.puntual.agenda.settings.service.notificationStep

/**
 * Devuelve la acción de "Activar notificaciones": pide el permiso con el diálogo del
 * sistema o, si Android ya no lo muestra, abre los ajustes de notificaciones de la app.
 */
// El permiso solo existe desde Android 13; antes, notificationStep manda a los ajustes y no lo pide.
@SuppressLint("InlinedApi")
@Composable
fun rememberEnableNotifications(viewModel: SettingsViewModel): () -> Unit {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        // Concedido o no, se vuelve a leer el estado para quitar o dejar el aviso.
        viewModel.refresh()
    }
    return {
        val canAskAgain = activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)
        val step = notificationStep(Build.VERSION.SDK_INT, state.status.notificationPermissionAsked, canAskAgain)
        when (step) {
            NotificationStep.REQUEST_PERMISSION -> {
                viewModel.permissionRequested()
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            NotificationStep.OPEN_SETTINGS -> context.openNotificationSettings()
        }
    }
}

/** Explicación en lenguaje claro, antes de que Android muestre su propio diálogo de permiso. */
@Composable
fun NotificationExplanationDialog(
    viewModel: SettingsViewModel,
    onContinue: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (!state.showNotificationExplanation) return
    ConfirmDialog(
        title = stringResource(R.string.notifications_explain_title),
        message = stringResource(R.string.notifications_explain_message),
        confirmText = stringResource(R.string.notifications_explain_confirm),
        confirmIcon = Icons.Filled.Check,
        confirmStyle = BigButtonStyle.PRIMARY,
        dismissText = stringResource(R.string.notifications_explain_dismiss),
        onConfirm = {
            viewModel.explanationAccepted()
            onContinue()
        },
        onDismiss = viewModel::explanationDismissed,
    )
}
