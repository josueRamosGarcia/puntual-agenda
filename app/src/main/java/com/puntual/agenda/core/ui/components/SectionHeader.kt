package com.puntual.agenda.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.puntual.agenda.R
import com.puntual.agenda.core.ui.theme.PuntualTheme

/** Encabezado de una sección (por ejemplo "Hoy" o "Vencidas"). */
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = color,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics { heading() },
    )
}

/**
 * Encabezado de un grupo de citas (un día, o "Vencidas"): una franja de color con el título.
 * [topGap] deja un espacio extra arriba para separarlo del grupo anterior, de modo que
 * quede claro que el título pertenece a las citas que van debajo y no a las de arriba.
 */
@Composable
fun GroupHeader(
    text: String,
    modifier: Modifier = Modifier,
    overdue: Boolean = false,
    topGap: Dp = 0.dp,
) {
    val colors = MaterialTheme.colorScheme
    val background = if (overdue) colors.errorContainer else colors.primaryContainer
    val content = if (overdue) colors.onErrorContainer else colors.onPrimaryContainer
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = content,
        modifier = modifier
            .padding(top = topGap)
            .fillMaxWidth()
            .background(background, MaterialTheme.shapes.medium)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .semantics { heading() },
    )
}

@Preview(showBackground = true)
@Composable
private fun SectionHeaderPreview() {
    PuntualTheme { SectionHeader(stringResource(R.string.preview_section)) }
}

@Preview(showBackground = true)
@Composable
private fun GroupHeaderPreview() {
    PuntualTheme {
        Column(Modifier.padding(16.dp)) {
            GroupHeader(stringResource(R.string.preview_section), overdue = true)
            GroupHeader(stringResource(R.string.preview_section), topGap = 20.dp)
        }
    }
}
