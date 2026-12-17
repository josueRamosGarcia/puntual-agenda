package com.puntual.agenda.appointments.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puntual.agenda.R
import com.puntual.agenda.appointments.controller.AppointmentDetailViewModel
import com.puntual.agenda.appointments.controller.DetailEvent
import com.puntual.agenda.appointments.controller.DetailUiState
import com.puntual.agenda.appointments.controller.PostponeOptions
import com.puntual.agenda.appointments.controller.ReminderRow
import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.entity.AppointmentStatus
import com.puntual.agenda.core.ui.components.BigButton
import com.puntual.agenda.core.ui.components.BigButtonStyle
import com.puntual.agenda.core.ui.components.ConfirmDialog
import com.puntual.agenda.core.ui.components.ScreenHeader
import com.puntual.agenda.core.ui.components.ErrorState
import com.puntual.agenda.core.ui.components.LoadingState
import com.puntual.agenda.core.ui.components.SectionHeader
import com.puntual.agenda.core.ui.theme.PuntualTheme
import com.puntual.agenda.core.util.DateFormats
import com.puntual.agenda.reminders.entity.ReminderOffset
import java.time.LocalDate
import java.time.ZoneId

/** Qué diálogo está abierto en la pantalla de detalle. */
private enum class DetailDialog { NONE, DELETE, POSTPONE, POSTPONE_DATE, POSTPONE_TIME }

@Composable
fun AppointmentDetailScreen(
    viewModel: AppointmentDetailViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onEvent: (DetailEvent) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsStateWithLifecycle()
    val postponeInThePast by viewModel.postponeInThePast.collectAsStateWithLifecycle()
    var dialog by rememberSaveable { mutableStateOf(DetailDialog.NONE) }
    var pickedEpochDay by rememberSaveable { mutableLongStateOf(0L) }

    LaunchedEffect(event) {
        event?.let {
            dialog = DetailDialog.NONE
            viewModel.eventHandled()
            onEvent(it)
        }
    }

    AppointmentDetailContent(
        state = state,
        onBack = onBack,
        onMarkDone = viewModel::markDone,
        onReopen = viewModel::reopen,
        onPostpone = { dialog = DetailDialog.POSTPONE },
        onEdit = onEdit,
        onDelete = { dialog = DetailDialog.DELETE },
        onRetry = viewModel::retry,
    )

    val content = state as? DetailUiState.Content ?: return
    val close = {
        dialog = DetailDialog.NONE
        viewModel.clearPostponeError()
    }
    val start = DateFormats.toLocal(content.appointment.startAtMillis, ZoneId.systemDefault())
    when (dialog) {
        DetailDialog.NONE -> Unit
        DetailDialog.DELETE -> ConfirmDialog(
            title = stringResource(R.string.delete_title),
            message = stringResource(R.string.delete_message),
            confirmText = stringResource(R.string.delete_confirm),
            confirmIcon = Icons.Filled.Delete,
            dismissText = stringResource(R.string.delete_dismiss),
            onConfirm = {
                dialog = DetailDialog.NONE
                viewModel.delete()
            },
            onDismiss = close,
        )
        DetailDialog.POSTPONE -> PostponeDialog(
            options = content.postponeOptions,
            onPick = viewModel::postpone,
            onChooseOther = { dialog = DetailDialog.POSTPONE_DATE },
            onDismiss = close,
        )
        DetailDialog.POSTPONE_DATE -> DatePickDialog(
            initial = start.toLocalDate(),
            onPick = {
                pickedEpochDay = it.toEpochDay()
                dialog = DetailDialog.POSTPONE_TIME
            },
            onDismiss = close,
        )
        DetailDialog.POSTPONE_TIME -> TimePickDialog(
            initial = start.toLocalTime(),
            onPick = {
                viewModel.postpone(
                    DateFormats.toMillis(LocalDate.ofEpochDay(pickedEpochDay), it, ZoneId.systemDefault()),
                )
            },
            onDismiss = close,
            error = if (postponeInThePast) stringResource(R.string.error_start_in_the_past) else null,
        )
    }
}

@Composable
private fun AppointmentDetailContent(
    state: DetailUiState,
    onBack: () -> Unit,
    onMarkDone: () -> Unit,
    onReopen: () -> Unit,
    onPostpone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit = {},
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(stringResource(R.string.title_appointment_detail), onBack = onBack)
        when (state) {
            DetailUiState.Loading -> LoadingState()
            DetailUiState.Error -> ErrorState(stringResource(R.string.error_load_appointment), onRetry)
            DetailUiState.NotFound -> Text(
                stringResource(R.string.appointment_not_found),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp),
            )
            is DetailUiState.Content -> {
                AppointmentData(state.appointment, state.overdue)
                Reminders(state)
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    val wide = Modifier.fillMaxWidth()
                    if (state.appointment.status == AppointmentStatus.PENDING) {
                        BigButton(stringResource(R.string.action_mark_done), Icons.Filled.Check, onMarkDone, wide)
                        BigButton(
                            stringResource(R.string.action_postpone), Icons.Filled.DateRange, onPostpone, wide,
                            style = BigButtonStyle.SECONDARY,
                        )
                    } else {
                        BigButton(stringResource(R.string.action_reopen), Icons.Filled.Refresh, onReopen, wide)
                    }
                    BigButton(
                        stringResource(R.string.action_edit), Icons.Filled.Edit, onEdit, wide,
                        style = BigButtonStyle.SECONDARY,
                    )
                    BigButton(
                        stringResource(R.string.action_delete), Icons.Filled.Delete, onDelete, wide,
                        style = BigButtonStyle.DANGER,
                    )
                }
            }
        }
    }
}

@Composable
private fun AppointmentData(appointment: Appointment, overdue: Boolean) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (overdue) OverdueLabel()
        Text(
            dateText(appointment.startAtMillis).replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            timeText(appointment.startAtMillis),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
        )
        LabeledValue(stringResource(R.string.field_clients), appointment.clients)
        if (appointment.situation.isNotBlank()) {
            LabeledValue(stringResource(R.string.field_situation), appointment.situation)
        }
        if (appointment.comments.isNotBlank()) {
            LabeledValue(stringResource(R.string.field_comments), appointment.comments)
        }
        if (appointment.postponedCount > 0) {
            Text(
                pluralStringResource(R.plurals.postponed_times, appointment.postponedCount, appointment.postponedCount),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Reminders(state: DetailUiState.Content) {
    SectionHeader(stringResource(R.string.section_reminders), Modifier.padding(top = 8.dp))
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.reminders.isEmpty()) {
            Text(stringResource(R.string.reminders_done), style = MaterialTheme.typography.bodyLarge)
        }
        state.reminders.forEach { row ->
            val name = stringResource(offsetLabel(row.offset))
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    if (row.upcoming) Icons.Filled.Check else Icons.Filled.Info,
                    contentDescription = null,
                    tint = if (row.upcoming) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp),
                )
                Text(
                    text = if (row.upcoming) {
                        stringResource(R.string.reminder_upcoming, name, reminderWhen(row, state.appointment))
                    } else {
                        stringResource(R.string.reminder_passed, name)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

/** La hora del aviso; si cae en un día distinto al de la cita, también el día. */
@Composable
private fun reminderWhen(row: ReminderRow, appointment: Appointment): String {
    val time = timeText(row.triggerAtMillis)
    val day = dateText(row.triggerAtMillis)
    return if (day == dateText(appointment.startAtMillis)) time else "$day, $time"
}

private fun offsetLabel(offset: ReminderOffset): Int = when (offset) {
    ReminderOffset.HOURS_24 -> R.string.offset_24_hours
    ReminderOffset.HOURS_12 -> R.string.offset_12_hours
    ReminderOffset.HOURS_3 -> R.string.offset_3_hours
    ReminderOffset.HOURS_1 -> R.string.offset_1_hour
    ReminderOffset.MINUTES_10 -> R.string.offset_10_minutes
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun AppointmentDetailPreview() {
    val now = System.currentTimeMillis()
    val start = now + 5 * 3_600_000
    PuntualTheme {
        AppointmentDetailContent(
            state = DetailUiState.Content(
                appointment = Appointment(
                    id = 1,
                    clients = stringResource(R.string.preview_client),
                    startAtMillis = start,
                    situation = stringResource(R.string.preview_situation),
                    createdAtMillis = now,
                    updatedAtMillis = now,
                ),
                overdue = false,
                reminders = ReminderOffset.entries.map {
                    val trigger = start - it.minutesBefore * 60_000
                    ReminderRow(it, trigger, trigger > now)
                },
                postponeOptions = PostponeOptions(start, true, start),
            ),
            onBack = {}, onMarkDone = {}, onReopen = {}, onPostpone = {}, onEdit = {}, onDelete = {},
        )
    }
}
