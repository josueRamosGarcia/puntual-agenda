package com.puntual.agenda.appointments.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puntual.agenda.R
import com.puntual.agenda.appointments.controller.AppointmentListUiState
import com.puntual.agenda.appointments.controller.AppointmentListViewModel
import com.puntual.agenda.appointments.controller.DayGroup
import com.puntual.agenda.appointments.controller.DayKind
import com.puntual.agenda.appointments.controller.GroupedAppointments
import com.puntual.agenda.appointments.entity.Appointment
import com.puntual.agenda.core.ui.components.EmptyState
import com.puntual.agenda.core.ui.components.ScreenHeader
import com.puntual.agenda.core.ui.components.SectionHeader
import com.puntual.agenda.core.ui.theme.PuntualTheme
import com.puntual.agenda.core.util.DateFormats
import java.time.LocalDate

@Composable
fun AppointmentListScreen(
    viewModel: AppointmentListViewModel,
    onOpen: (Int) -> Unit,
    notificationsOff: Boolean,
    onEnableNotifications: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AppointmentListContent(state, onOpen, notificationsOff, onEnableNotifications)
}

/** Botón "Nueva cita". Lo coloca la navegación, para que el Snackbar no lo tape. */
@Composable
fun NewAppointmentButton(onClick: () -> Unit) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        // Material oculta el texto a TalkBack, así que el nombre del botón va en el icono.
        icon = {
            Icon(Icons.Filled.Add, stringResource(R.string.action_new_appointment), Modifier.size(32.dp))
        },
        text = { Text(stringResource(R.string.action_new_appointment), style = MaterialTheme.typography.labelLarge) },
    )
}

@Composable
private fun AppointmentListContent(
    state: AppointmentListUiState,
    onOpen: (Int) -> Unit,
    notificationsOff: Boolean = false,
    onEnableNotifications: () -> Unit = {},
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.title_appointments))
        if (notificationsOff) {
            NotificationsOffBanner(onEnableNotifications, Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        }
        when {
            state.loading -> Unit
            state.grouped.isEmpty -> EmptyState(
                stringResource(R.string.empty_appointments),
                Icons.Filled.DateRange,
                Modifier.padding(bottom = 80.dp),
            )
            else -> LazyColumn(
                // El espacio de abajo evita que "Nueva cita" tape la última tarjeta.
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.grouped.overdue.isNotEmpty()) {
                    item(key = "overdue") {
                        SectionHeader(
                            stringResource(R.string.section_overdue),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    items(state.grouped.overdue, key = { it.id }) {
                        AppointmentCard(it, overdue = true, onClick = { onOpen(it.id) })
                    }
                }
                state.grouped.days.forEach { group ->
                    item(key = "day-${group.date}") { SectionHeader(dayTitle(group)) }
                    items(group.appointments, key = { it.id }) {
                        AppointmentCard(it, overdue = false, onClick = { onOpen(it.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun dayTitle(group: DayGroup): String {
    val date = DateFormats.date(group.date, LocalDate.now())
    return when (group.kind) {
        DayKind.TODAY -> stringResource(R.string.section_today, date)
        DayKind.TOMORROW -> stringResource(R.string.section_tomorrow, date)
        DayKind.OTHER -> date.replaceFirstChar { it.uppercase() }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppointmentListPreview() {
    val now = System.currentTimeMillis()
    val client = stringResource(R.string.preview_client)
    fun sample(id: Int, start: Long) = Appointment(
        id = id,
        clients = client,
        startAtMillis = start,
        createdAtMillis = now,
        updatedAtMillis = now,
    )
    PuntualTheme {
        AppointmentListContent(
            AppointmentListUiState(
                loading = false,
                grouped = GroupedAppointments(
                    overdue = listOf(sample(1, now - 7_200_000)),
                    days = listOf(DayGroup(LocalDate.now(), DayKind.TODAY, listOf(sample(2, now + 7_200_000)))),
                ),
            ),
            onOpen = {},
            notificationsOff = true,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyAppointmentListPreview() {
    PuntualTheme { AppointmentListContent(AppointmentListUiState(loading = false), onOpen = {}) }
}
