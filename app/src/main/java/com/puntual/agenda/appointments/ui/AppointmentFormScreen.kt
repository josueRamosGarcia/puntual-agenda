package com.puntual.agenda.appointments.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puntual.agenda.R
import com.puntual.agenda.appointments.controller.AppointmentFormUiState
import com.puntual.agenda.appointments.controller.AppointmentFormViewModel
import com.puntual.agenda.appointments.controller.FormOutcome
import com.puntual.agenda.appointments.service.ClientsError
import com.puntual.agenda.appointments.service.StartError
import com.puntual.agenda.appointments.service.ValidationErrors
import com.puntual.agenda.core.ui.components.BigButton
import com.puntual.agenda.core.ui.components.BigButtonStyle
import com.puntual.agenda.core.ui.components.LoadingState
import com.puntual.agenda.core.ui.components.ScreenHeader
import com.puntual.agenda.core.ui.theme.PuntualTheme
import com.puntual.agenda.core.util.DateFormats
import kotlinx.coroutines.Dispatchers
import java.time.LocalDate
import java.time.LocalTime

private enum class FormPicker { NONE, DATE, TIME }

/** Pantalla para crear o editar una cita (lo decide el ViewModel). */
@Composable
fun AppointmentFormScreen(
    viewModel: AppointmentFormViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    // Main.immediate: el texto escrito vuelve al campo sin retraso y el cursor no salta.
    val state by viewModel.uiState.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    var picker by rememberSaveable { mutableStateOf(FormPicker.NONE) }

    LaunchedEffect(state.outcome) {
        when (state.outcome) {
            FormOutcome.SAVED -> onSaved()
            FormOutcome.NOT_FOUND -> onBack()
            null -> Unit
        }
    }

    AppointmentFormContent(
        state = state,
        onBack = onBack,
        onClientsChange = viewModel::onClientsChange,
        onPickDate = { picker = FormPicker.DATE },
        onPickTime = { picker = FormPicker.TIME },
        onSituationChange = viewModel::onSituationChange,
        onCommentsChange = viewModel::onCommentsChange,
        onSave = viewModel::save,
    )

    when (picker) {
        FormPicker.NONE -> Unit
        FormPicker.DATE -> DatePickDialog(
            initial = state.date,
            onPick = {
                viewModel.onDateChange(it)
                picker = FormPicker.NONE
            },
            onDismiss = { picker = FormPicker.NONE },
        )
        FormPicker.TIME -> TimePickDialog(
            initial = state.time,
            onPick = {
                viewModel.onTimeChange(it)
                picker = FormPicker.NONE
            },
            onDismiss = { picker = FormPicker.NONE },
        )
    }
}

@Composable
private fun AppointmentFormContent(
    state: AppointmentFormUiState,
    onBack: () -> Unit,
    onClientsChange: (String) -> Unit,
    onPickDate: () -> Unit,
    onPickTime: () -> Unit,
    onSituationChange: (String) -> Unit,
    onCommentsChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(
            stringResource(if (state.isEditing) R.string.title_edit_appointment else R.string.title_new_appointment),
            onBack = onBack,
        )
        if (state.loading) {
            LoadingState()
            return@Column
        }
        if (state.loadFailed) {
            Text(
                stringResource(R.string.error_load_form),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp),
            )
            return@Column
        }

        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            val clientsError = state.errors.clients?.let {
                when (it) {
                    ClientsError.EMPTY -> stringResource(R.string.error_clients_empty)
                }
            }
            Field(
                label = stringResource(R.string.field_clients),
                value = state.clients,
                onValueChange = onClientsChange,
                error = clientsError,
                capitalization = KeyboardCapitalization.Words,
            )

            PickerField(
                text = stringResource(R.string.field_date_value, DateFormats.date(state.date, LocalDate.now())),
                buttonText = stringResource(R.string.action_change_date),
                isDate = true,
                onClick = onPickDate,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PickerField(
                    text = stringResource(R.string.field_time_value, DateFormats.time(state.time, is24HourClock())),
                    buttonText = stringResource(R.string.action_change_time),
                    isDate = false,
                    onClick = onPickTime,
                )
                state.errors.start?.let {
                    ErrorText(
                        stringResource(
                            when (it) {
                                StartError.MISSING -> R.string.error_start_missing
                                StartError.IN_THE_PAST -> R.string.error_start_in_the_past
                            },
                        ),
                    )
                }
            }

            Field(
                label = stringResource(R.string.field_situation),
                value = state.situation,
                onValueChange = onSituationChange,
                hint = stringResource(R.string.field_situation_hint),
            )

            Field(
                label = stringResource(R.string.field_comments),
                value = state.comments,
                onValueChange = onCommentsChange,
                hint = stringResource(R.string.field_comments_hint),
                minLines = 3,
            )

            // Se repite junto al botón: el campo con el error puede quedar fuera de la vista.
            if (!state.errors.isValid) ErrorText(stringResource(R.string.error_check_form))
            if (state.saveFailed) ErrorText(stringResource(R.string.error_save_failed))

            BigButton(
                text = stringResource(R.string.action_save_appointment),
                icon = Icons.Filled.Check,
                onClick = onSave,
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    hint: String? = null,
    error: String? = null,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    minLines: Int = 1,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { if (error != null) error(error) },
            textStyle = MaterialTheme.typography.bodyLarge,
            label = { Text(label) },
            isError = error != null,
            minLines = minLines,
            keyboardOptions = KeyboardOptions(capitalization = capitalization),
        )
        if (error != null) {
            ErrorText(error)
        } else if (hint != null) {
            Text(
                hint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PickerField(text: String, buttonText: String, isDate: Boolean, onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text, style = MaterialTheme.typography.titleLarge)
        BigButton(
            text = buttonText,
            icon = if (isDate) Icons.Filled.DateRange else Icons.Filled.Edit,
            onClick = onClick,
            style = BigButtonStyle.SECONDARY,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ErrorText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun AppointmentFormPreview() {
    PuntualTheme {
        AppointmentFormContent(
            state = AppointmentFormUiState(
                loading = false,
                isEditing = false,
                date = LocalDate.now().plusDays(1),
                time = LocalTime.of(9, 0),
            ),
            onBack = {}, onClientsChange = {}, onPickDate = {}, onPickTime = {},
            onSituationChange = {}, onCommentsChange = {}, onSave = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun AppointmentFormErrorsPreview() {
    PuntualTheme {
        AppointmentFormContent(
            state = AppointmentFormUiState(
                loading = false,
                isEditing = true,
                date = LocalDate.now(),
                time = LocalTime.of(9, 0),
                errors = ValidationErrors(ClientsError.EMPTY, StartError.IN_THE_PAST),
            ),
            onBack = {}, onClientsChange = {}, onPickDate = {}, onPickTime = {},
            onSituationChange = {}, onCommentsChange = {}, onSave = {},
        )
    }
}
