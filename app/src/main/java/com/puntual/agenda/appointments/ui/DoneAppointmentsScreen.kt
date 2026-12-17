package com.puntual.agenda.appointments.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puntual.agenda.R
import com.puntual.agenda.appointments.controller.AppointmentListViewModel
import com.puntual.agenda.appointments.controller.DoneListUiState
import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.appointments.entity.AppointmentStatus
import com.puntual.agenda.core.ui.components.BigButton
import com.puntual.agenda.core.ui.components.BigButtonStyle
import com.puntual.agenda.core.ui.components.EmptyState
import com.puntual.agenda.core.ui.components.ErrorState
import com.puntual.agenda.core.ui.components.LoadingState
import com.puntual.agenda.core.ui.components.ScreenHeader
import com.puntual.agenda.core.ui.theme.PuntualTheme

@Composable
fun DoneAppointmentsScreen(
    viewModel: AppointmentListViewModel,
    onOpen: (Int) -> Unit,
    onReopen: (Int) -> Unit,
) {
    val state by viewModel.doneState.collectAsStateWithLifecycle()
    DoneAppointmentsContent(state, onOpen, onReopen, onRetry = viewModel::retry)
}

@Composable
private fun DoneAppointmentsContent(
    state: DoneListUiState,
    onOpen: (Int) -> Unit,
    onReopen: (Int) -> Unit,
    onRetry: () -> Unit = {},
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.title_done))
        when {
            state.loading -> LoadingState()
            state.error -> ErrorState(stringResource(R.string.error_load_appointments), onRetry)
            state.appointments.isEmpty() -> EmptyState(
                stringResource(R.string.empty_done),
                Icons.Filled.CheckCircle,
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(state.appointments, key = { it.id }) { appointment ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppointmentSummary(appointment, showDate = true)
                            BigButton(
                                text = stringResource(R.string.action_view_details),
                                icon = Icons.Filled.Info,
                                onClick = { onOpen(appointment.id) },
                                style = BigButtonStyle.SECONDARY,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            BigButton(
                                text = stringResource(R.string.action_reopen),
                                icon = Icons.Filled.Refresh,
                                onClick = { onReopen(appointment.id) },
                                style = BigButtonStyle.SECONDARY,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DoneAppointmentsPreview() {
    val now = System.currentTimeMillis()
    PuntualTheme {
        DoneAppointmentsContent(
            DoneListUiState(
                loading = false,
                appointments = listOf(
                    Appointment(
                        id = 1,
                        clients = stringResource(R.string.preview_client),
                        startAtMillis = now,
                        status = AppointmentStatus.DONE,
                        createdAtMillis = now,
                        updatedAtMillis = now,
                        completedAtMillis = now,
                    ),
                ),
            ),
            onOpen = {},
            onReopen = {},
        )
    }
}
