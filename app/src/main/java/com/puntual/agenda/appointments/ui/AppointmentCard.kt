package com.puntual.agenda.appointments.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.puntual.agenda.R
import com.puntual.agenda.appointments.entity.Appointment

/** Etiqueta "Vencida": lleva texto e icono, no depende solo del color. */
@Composable
internal fun OverdueLabel(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Filled.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(28.dp),
        )
        Text(
            stringResource(R.string.label_overdue),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
internal fun SituationLabel(situation: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            situation,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

/**
 * Datos principales de una cita dentro de una tarjeta.
 * @param trailing texto opcional a la derecha de los clientes (baja de renglón si no cabe).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppointmentSummary(
    appointment: Appointment,
    showDate: Boolean,
    overdue: Boolean = false,
    trailing: String? = null,
) {
    if (overdue) OverdueLabel()
    if (showDate) {
        Text(dateText(appointment.startAtMillis), style = MaterialTheme.typography.bodyLarge)
    }
    Text(
        timeText(appointment.startAtMillis),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
    )
    if (trailing == null) {
        Text(appointment.clients, style = MaterialTheme.typography.titleLarge)
    } else {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                appointment.clients,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(end = 12.dp),
            )
            Text(
                trailing,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
    if (appointment.situation.isNotBlank()) SituationLabel(appointment.situation)
}

/** Tarjeta de una cita pendiente. Toda la tarjeta abre el detalle. */
@Composable
internal fun AppointmentCard(
    appointment: Appointment,
    overdue: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (overdue) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.error)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        },
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppointmentSummary(
                appointment,
                showDate = overdue,
                overdue = overdue,
                // Pista visible de que la tarjeta se puede tocar.
                trailing = stringResource(R.string.action_view_appointment),
            )
        }
    }
}
