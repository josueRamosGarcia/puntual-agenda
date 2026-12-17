package com.puntual.agenda.appointments.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.puntual.agenda.R
import com.puntual.agenda.appointments.controller.PostponeOptions
import com.puntual.agenda.core.ui.components.BigButton
import com.puntual.agenda.core.ui.components.BigButtonStyle

/** Las tres formas de posponer. Cada opción rápida muestra el día al que se movería. */
@Composable
internal fun PostponeDialog(
    options: PostponeOptions,
    onPick: (Long) -> Unit,
    onChooseOther: () -> Unit,
    onDismiss: () -> Unit,
) {
    val wide = Modifier.fillMaxWidth()
    // Esquinas poco redondeadas: con varias líneas, un botón ovalado recorta el texto.
    val shape = RoundedCornerShape(16.dp)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.postpone_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val nextDay = if (options.nextDayIsTomorrow) R.string.postpone_tomorrow else R.string.postpone_next_day
                BigButton(
                    stringResource(nextDay, dateText(options.nextDayMillis), timeText(options.nextDayMillis)),
                    Icons.Filled.DateRange, { onPick(options.nextDayMillis) }, wide,
                    style = BigButtonStyle.SECONDARY,
                    shape = shape,
                )
                BigButton(
                    stringResource(R.string.postpone_week, dateText(options.nextWeekMillis), timeText(options.nextWeekMillis)),
                    Icons.Filled.DateRange, { onPick(options.nextWeekMillis) }, wide,
                    style = BigButtonStyle.SECONDARY,
                    shape = shape,
                )
                BigButton(
                    stringResource(R.string.postpone_other), Icons.Filled.Edit, onChooseOther, wide,
                    style = BigButtonStyle.SECONDARY,
                    shape = shape,
                )
            }
        },
        confirmButton = {
            BigButton(
                stringResource(R.string.action_cancel), Icons.Filled.Close, onDismiss, wide,
                style = BigButtonStyle.SECONDARY,
            )
        },
    )
}
