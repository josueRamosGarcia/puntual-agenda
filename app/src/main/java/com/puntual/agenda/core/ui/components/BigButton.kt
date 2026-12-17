package com.puntual.agenda.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.puntual.agenda.R
import com.puntual.agenda.core.ui.theme.PuntualTheme

enum class BigButtonStyle { PRIMARY, SECONDARY, DANGER }

/** Botón grande (mínimo 56 dp de alto) que siempre muestra icono y texto. */
@Composable
fun BigButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: BigButtonStyle = BigButtonStyle.PRIMARY,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
) {
    val sizedModifier = modifier.heightIn(min = 56.dp)
    val padding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    val content: @Composable () -> Unit = {
        // El icono es decorativo: TalkBack ya lee el texto del botón.
        Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }

    when (style) {
        BigButtonStyle.SECONDARY -> OutlinedButton(
            onClick = onClick,
            modifier = sizedModifier,
            enabled = enabled,
            shape = shape,
            contentPadding = padding,
        ) { content() }

        BigButtonStyle.PRIMARY, BigButtonStyle.DANGER -> Button(
            onClick = onClick,
            modifier = sizedModifier,
            enabled = enabled,
            shape = shape,
            contentPadding = padding,
            // Deshabilitado: gris claro con texto oscuro, que sigue leyéndose bien (Material lo deja casi invisible).
            colors = if (style == BigButtonStyle.DANGER) {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                ButtonDefaults.buttonColors(
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        ) { content() }
    }
}

@Preview(showBackground = true)
@Composable
private fun BigButtonPreview() {
    PuntualTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton(stringResource(R.string.preview_button_primary), Icons.Filled.Check, {})
            BigButton(
                stringResource(R.string.preview_button_secondary), Icons.Filled.Edit, {},
                style = BigButtonStyle.SECONDARY,
            )
            BigButton(
                stringResource(R.string.preview_button_danger), Icons.Filled.Delete, {},
                style = BigButtonStyle.DANGER,
            )
        }
    }
}
