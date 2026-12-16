package com.puntual.agenda.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puntual.agenda.R
import com.puntual.agenda.core.ui.theme.PuntualTheme

/** Diálogo de confirmación con dos botones grandes, uno debajo del otro. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    confirmIcon: ImageVector,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissIcon: ImageVector = Icons.Filled.Close,
    confirmStyle: BigButtonStyle = BigButtonStyle.DANGER,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Text(
                message,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.verticalScroll(rememberScrollState()),
            )
        },
        // Los dos botones van juntos aquí para poder apilarlos a lo ancho.
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BigButton(
                    text = confirmText,
                    icon = confirmIcon,
                    onClick = onConfirm,
                    style = confirmStyle,
                    modifier = Modifier.fillMaxWidth(),
                )
                BigButton(
                    text = dismissText,
                    icon = dismissIcon,
                    onClick = onDismiss,
                    style = BigButtonStyle.SECONDARY,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    )
}

@Preview
@Composable
private fun ConfirmDialogPreview() {
    PuntualTheme {
        ConfirmDialog(
            title = stringResource(R.string.preview_dialog_title),
            message = stringResource(R.string.preview_dialog_message),
            confirmText = stringResource(R.string.preview_dialog_confirm),
            confirmIcon = Icons.Filled.Delete,
            dismissText = stringResource(R.string.preview_dialog_dismiss),
            onConfirm = {},
            onDismiss = {},
        )
    }
}
