package com.puntual.agenda.appointments.ui

import android.annotation.SuppressLint
import android.content.ContextWrapper
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.puntual.agenda.R
import com.puntual.agenda.core.ui.components.BigButton
import com.puntual.agenda.core.ui.components.BigButtonStyle
import com.puntual.agenda.core.util.DateFormats
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.util.Locale

private const val MILLIS_PER_DAY = 86_400_000L

/**
 * Los selectores de Material usan el idioma del teléfono; aquí los forzamos a español.
 * El aviso de lint no aplica: Puntual se instala como APK (no hay descarga de idiomas de Play).
 */
@SuppressLint("AppBundleLocaleChanges")
@Composable
private fun InSpanish(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val spanishConfiguration = remember(configuration) {
        Configuration(configuration).apply { setLocale(Locale.forLanguageTag("es")) }
    }
    val spanishContext = remember(context, spanishConfiguration) {
        val resources = context.createConfigurationContext(spanishConfiguration).resources
        object : ContextWrapper(context) {
            override fun getResources() = resources
        }
    }
    CompositionLocalProvider(
        LocalConfiguration provides spanishConfiguration,
        LocalContext provides spanishContext,
        content = content,
    )
}

@Composable
private fun PickerDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        // Va dentro del Dialog porque cada diálogo vuelve a leer el idioma del teléfono.
        InSpanish {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    content()
                    Column(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        BigButton(
                            text = stringResource(R.string.action_accept),
                            icon = Icons.Filled.Check,
                            onClick = onConfirm,
                            enabled = confirmEnabled,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        BigButton(
                            text = stringResource(R.string.action_cancel),
                            icon = Icons.Filled.Close,
                            onClick = onDismiss,
                            style = BigButtonStyle.SECONDARY,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

/** Calendario para elegir un día, de hoy en adelante. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DatePickDialog(
    initial: LocalDate,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val today = LocalDate.now()
    val selectable = remember(today) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) =
                utcTimeMillis >= today.toEpochDay() * MILLIS_PER_DAY

            override fun isSelectableYear(year: Int) = year >= today.year
        }
    }
    InSpanish {
        // El calendario de Material trabaja con la medianoche en UTC.
        val state = rememberDatePickerState(
            initialSelectedDateMillis = maxOf(initial, today).atStartOfDay(ZoneOffset.UTC)
                .toInstant().toEpochMilli(),
            selectableDates = selectable,
        )
        val selected = state.selectedDateMillis?.let { LocalDate.ofEpochDay(it / MILLIS_PER_DAY) }
        PickerDialog(
            onConfirm = { selected?.let(onPick) },
            onDismiss = onDismiss,
            confirmEnabled = selected != null,
        ) {
            DatePicker(
                state = state,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Text(
                        stringResource(R.string.picker_date_title),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                },
                headline = {
                    Text(
                        selected?.let { DateFormats.date(it, today) }.orEmpty(),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
                    )
                },
            )
        }
    }
}

/** Reloj para elegir la hora, en 12 o 24 horas según el teléfono. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TimePickDialog(
    initial: LocalTime,
    onPick: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
    error: String? = null,
) {
    val state = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = is24HourClock(),
    )
    PickerDialog(
        onConfirm = { onPick(LocalTime.of(state.hour, state.minute)) },
        onDismiss = onDismiss,
    ) {
        Text(
            stringResource(R.string.picker_time_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
        )
        // El selector de "a. m. / p. m." tiene casillas pequeñas: con 24 sp no cabe.
        val typography = MaterialTheme.typography
        MaterialTheme(
            typography = typography.copy(
                titleMedium = typography.titleMedium.copy(
                    fontSize = 18.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            ),
        ) {
            TimePicker(state = state)
        }
        if (error != null) {
            Text(
                error,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
    }
}
