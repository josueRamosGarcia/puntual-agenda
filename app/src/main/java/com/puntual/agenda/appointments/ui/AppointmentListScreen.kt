package com.puntual.agenda.appointments.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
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
import com.puntual.agenda.core.ui.components.ErrorState
import com.puntual.agenda.core.ui.components.LoadingState
import com.puntual.agenda.core.ui.components.GroupHeader
import com.puntual.agenda.core.ui.components.ScreenHeader
import com.puntual.agenda.core.ui.theme.PuntualTheme
import com.puntual.agenda.core.util.DateFormats
import java.time.LocalDate

/** Espacio extra que separa un día del anterior (se suma a los 12 dp normales entre elementos). */
private val GROUP_GAP = 20.dp

@Composable
fun AppointmentListScreen(
    viewModel: AppointmentListViewModel,
    onOpen: (Int) -> Unit,
    notificationsOff: Boolean,
    onEnableNotifications: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AppointmentListContent(
        state = state,
        onOpen = onOpen,
        onQueryChange = viewModel::onQueryChange,
        onRetry = viewModel::retry,
        notificationsOff = notificationsOff,
        onEnableNotifications = onEnableNotifications,
    )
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
    onQueryChange: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    notificationsOff: Boolean = false,
    onEnableNotifications: () -> Unit = {},
) {
    // La búsqueda solo aparece cuando hay algo que buscar.
    val showSearch = state.hasAppointments || state.query.isNotBlank()
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.title_appointments))
        when {
            state.loading -> LoadingState()
            state.error -> ErrorState(stringResource(R.string.error_load_appointments), onRetry)
            !showSearch -> {
                if (notificationsOff) {
                    NotificationsOffBanner(onEnableNotifications, Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
                EmptyState(
                    stringResource(R.string.empty_appointments),
                    Icons.Filled.DateRange,
                    Modifier.padding(bottom = 80.dp),
                )
            }
            else -> {
                SearchField(state.query, onQueryChange)
                LazyColumn(
                    // El espacio de abajo evita que "Nueva cita" tape la última tarjeta.
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // El aviso va dentro de la lista: si la letra es grande, se va con el desplazamiento.
                    if (notificationsOff) {
                        item(key = "notifications-off") {
                            NotificationsOffBanner(onEnableNotifications, Modifier.padding(top = 8.dp))
                        }
                    }
                    if (state.grouped.isEmpty) {
                        item(key = "no-results") {
                            Text(
                                stringResource(R.string.search_no_results, state.query.trim()),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(vertical = 16.dp),
                            )
                        }
                    }
                    // Cada título lleva espacio extra arriba (separa del grupo anterior) y poco abajo
                    // (lo pega a sus citas). Solo el primero de la lista no lo necesita.
                    val hasOverdue = state.grouped.overdue.isNotEmpty()
                    if (hasOverdue) {
                        item(key = "overdue") {
                            GroupHeader(
                                stringResource(R.string.section_overdue),
                                overdue = true,
                                topGap = if (notificationsOff) GROUP_GAP else 0.dp,
                            )
                        }
                        items(state.grouped.overdue, key = { it.id }) {
                            AppointmentCard(it, overdue = true, onClick = { onOpen(it.id) })
                        }
                    }
                    state.grouped.days.forEachIndexed { index, group ->
                        val isFirstOfList = index == 0 && !hasOverdue && !notificationsOff
                        item(key = "day-${group.date}") {
                            GroupHeader(dayTitle(group), topGap = if (isFirstOfList) 0.dp else GROUP_GAP)
                        }
                        items(group.appointments, key = { it.id }) {
                            AppointmentCard(it, overdue = false, onClick = { onOpen(it.id) })
                        }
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

/** Campo "Buscar cliente". Filtra la lista mientras se escribe. */
@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        textStyle = MaterialTheme.typography.bodyLarge,
        label = { Text(stringResource(R.string.search_label)) },
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.search_clear))
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Search,
        ),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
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
                    days = listOf(
                        DayGroup(LocalDate.now(), DayKind.TODAY, listOf(sample(2, now + 7_200_000))),
                        DayGroup(
                            LocalDate.now().plusDays(1),
                            DayKind.TOMORROW,
                            listOf(sample(3, now + 90_000_000), sample(4, now + 93_600_000)),
                        ),
                    ),
                ),
                hasAppointments = true,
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

@Preview(showBackground = true)
@Composable
private fun NoSearchResultsPreview() {
    PuntualTheme {
        AppointmentListContent(
            AppointmentListUiState(loading = false, query = "Pérez", hasAppointments = true),
            onOpen = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorAppointmentListPreview() {
    PuntualTheme { AppointmentListContent(AppointmentListUiState(loading = false, error = true), onOpen = {}) }
}
