package com.puntual.agenda.core.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.puntual.agenda.PuntualApp
import com.puntual.agenda.R
import com.puntual.agenda.appointments.controller.DetailEvent
import com.puntual.agenda.appointments.controller.MessagesViewModel
import com.puntual.agenda.appointments.controller.UiMessage
import com.puntual.agenda.appointments.controller.appointmentViewModelFactory
import com.puntual.agenda.appointments.ui.AppointmentDetailScreen
import com.puntual.agenda.appointments.ui.AppointmentFormScreen
import com.puntual.agenda.appointments.ui.AppointmentListScreen
import com.puntual.agenda.appointments.ui.DoneAppointmentsScreen
import com.puntual.agenda.appointments.ui.NewAppointmentButton
import com.puntual.agenda.core.ui.components.MessageSnackbar
import com.puntual.agenda.core.util.DateFormats
import com.puntual.agenda.settings.controller.SettingsViewModel
import com.puntual.agenda.settings.controller.settingsViewModelFactory
import com.puntual.agenda.settings.ui.NotificationExplanationDialog
import com.puntual.agenda.settings.ui.SettingsScreen
import com.puntual.agenda.settings.ui.rememberEnableNotifications
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import java.time.ZoneId

private enum class Tab(val route: String, @param:StringRes val label: Int, val icon: ImageVector) {
    APPOINTMENTS(Routes.APPOINTMENTS, R.string.tab_appointments, Icons.Filled.DateRange),
    DONE(Routes.DONE, R.string.tab_done, Icons.Filled.CheckCircle),
    SETTINGS(Routes.SETTINGS, R.string.tab_settings, Icons.Filled.Settings),
}

/**
 * Ejecuta [block] solo si la pantalla está activa. Así un doble toque
 * no abre dos pantallas ni vuelve atrás dos veces.
 */
private fun NavBackStackEntry.ifResumed(block: () -> Unit) {
    if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) block()
}

private const val SAVED_MESSAGE_MILLIS = 2_000L
private const val UNDO_MESSAGE_MILLIS = 5_000L

/** Muestra en el Snackbar el mensaje pendiente y atiende el botón "Deshacer". */
@Composable
private fun MessageEffect(messages: MessagesViewModel, hostState: SnackbarHostState) {
    val message = messages.message.collectAsStateWithLifecycle().value ?: return
    val text = when (message) {
        is UiMessage.Saved -> stringResource(R.string.message_saved)
        is UiMessage.Deleted -> stringResource(R.string.message_deleted)
        is UiMessage.Reopened -> stringResource(R.string.message_reopened)
        is UiMessage.Failed -> stringResource(R.string.message_failed)
        is UiMessage.MarkedDone -> stringResource(R.string.message_marked_done)
        is UiMessage.Postponed -> {
            val date = DateFormats.toLocal(message.newStartAtMillis, ZoneId.systemDefault()).toLocalDate()
            stringResource(R.string.message_postponed, DateFormats.date(date, LocalDate.now()))
        }
    }
    val canUndo = message is UiMessage.MarkedDone || message is UiMessage.Postponed
    val undoLabel = if (canUndo) stringResource(R.string.action_undo) else null
    LaunchedEffect(message) {
        // "Cita guardada" no pide nada y se quita a los 2 segundos; los demás mensajes
        // (con "Deshacer" o sin él) duran 5 segundos, en vez de los ~10 de SnackbarDuration.Long.
        val seconds = if (message is UiMessage.Saved) SAVED_MESSAGE_MILLIS else UNDO_MESSAGE_MILLIS
        val result = withTimeoutOrNull(seconds) {
            hostState.showSnackbar(text, undoLabel, duration = SnackbarDuration.Indefinite)
        }
        if (result == SnackbarResult.ActionPerformed) messages.undo(message)
        messages.dismiss(message)
    }
}

/** Contiene todas las pantallas y la barra inferior con las 3 pestañas. */
@Composable
fun PuntualNavHost(
    appointmentToOpen: Int? = null,
    onAppointmentOpened: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val context = LocalContext.current
    val container = (context.applicationContext as PuntualApp).container
    val factory = remember { appointmentViewModelFactory(container) }
    // Vive con la Activity, por eso se crea aquí y no dentro de una pantalla.
    val messages: MessagesViewModel = viewModel(factory = factory)
    val snackbarHostState = remember { SnackbarHostState() }
    MessageEffect(messages, snackbarHostState)

    // Estado de los permisos: lo comparten "Ajustes", el aviso de "Citas" y la explicación inicial.
    val settings: SettingsViewModel = viewModel(factory = remember { settingsViewModelFactory(container) })
    val settingsState by settings.uiState.collectAsStateWithLifecycle()
    val enableNotifications = rememberEnableNotifications(settings)
    // Al volver de los ajustes del teléfono se vuelve a leer qué quedó activado.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { settings.refresh() }
    NotificationExplanationDialog(settings, onContinue = enableNotifications)

    // Al tocar una notificación se abre el detalle de esa cita. Se espera a que la
    // navegación esté lista (backStackEntry != null) para no navegar demasiado pronto.
    val navigationReady = backStackEntry != null
    LaunchedEffect(appointmentToOpen, navigationReady) {
        val id = appointmentToOpen
        if (id == null || !navigationReady) return@LaunchedEffect
        val current = navController.currentBackStackEntry
        val alreadyThere = current?.destination?.route == Routes.APPOINTMENT_DETAIL &&
            current.arguments?.getInt(Routes.ARG_ID) == id
        if (!alreadyThere) navController.navigate(Routes.appointmentDetail(id))
        onAppointmentOpened()
    }

    fun openDetail(from: NavBackStackEntry, id: Int) =
        from.ifResumed { navController.navigate(Routes.appointmentDetail(id)) }
    // La barra inferior solo se muestra en las pantallas principales.
    val showBottomBar = destination == null || Tab.entries.any { it.route == destination.route }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) { MessageSnackbar(it) } },
        floatingActionButton = {
            val entry = backStackEntry
            if (entry != null && destination?.route == Routes.APPOINTMENTS) {
                NewAppointmentButton {
                    entry.ifResumed { navController.navigate(Routes.NEW_APPOINTMENT) }
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = destination?.hierarchy?.any { it.route == tab.route } == true,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            // El texto de la pestaña ya la describe para TalkBack.
                            icon = { Icon(tab.icon, contentDescription = null, Modifier.size(32.dp)) },
                            label = {
                                Text(stringResource(tab.label), style = MaterialTheme.typography.labelMedium)
                            },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        val idArgument = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })
        NavHost(
            navController = navController,
            startDestination = Routes.APPOINTMENTS,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            composable(Routes.APPOINTMENTS) { entry ->
                AppointmentListScreen(
                    viewModel(factory = factory),
                    onOpen = { openDetail(entry, it) },
                    notificationsOff = !settingsState.status.notificationsEnabled,
                    onEnableNotifications = enableNotifications,
                )
            }
            composable(Routes.DONE) { entry ->
                DoneAppointmentsScreen(
                    viewModel(factory = factory),
                    onOpen = { openDetail(entry, it) },
                    onReopen = messages::reopen,
                )
            }
            composable(Routes.SETTINGS) { SettingsScreen(settings, enableNotifications) }

            // Al guardar se vuelve a la lista de la que se venía (Hechas o Citas).
            val onSaved: () -> Unit = {
                messages.show(UiMessage.Saved())
                if (!navController.popBackStack(Routes.DONE, inclusive = false)) {
                    navController.popBackStack(Routes.APPOINTMENTS, inclusive = false)
                }
            }
            composable(Routes.NEW_APPOINTMENT) { entry ->
                AppointmentFormScreen(
                    viewModel(factory = factory),
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    onSaved = onSaved,
                )
            }
            composable(Routes.EDIT_APPOINTMENT, arguments = idArgument) { entry ->
                AppointmentFormScreen(
                    viewModel(factory = factory),
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    onSaved = onSaved,
                )
            }
            composable(Routes.APPOINTMENT_DETAIL, arguments = idArgument) { entry ->
                val id = checkNotNull(entry.arguments).getInt(Routes.ARG_ID)
                AppointmentDetailScreen(
                    viewModel(factory = factory),
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    onEdit = { entry.ifResumed { navController.navigate(Routes.editAppointment(id)) } },
                    onEvent = { event ->
                        val close = { navController.popBackStack(entry.destination.id, inclusive = true) }
                        when (event) {
                            DetailEvent.MarkedDone -> {
                                messages.show(UiMessage.MarkedDone(id))
                                close()
                            }
                            DetailEvent.Deleted -> {
                                messages.show(UiMessage.Deleted())
                                close()
                            }
                            DetailEvent.Reopened -> messages.show(UiMessage.Reopened())
                            DetailEvent.Failed -> messages.show(UiMessage.Failed())
                            // Se vuelve a la lista: aquí el Snackbar taparía "Editar" y "Eliminar".
                            is DetailEvent.Postponed -> {
                                messages.show(
                                    UiMessage.Postponed(id, event.previousStartAtMillis, event.newStartAtMillis),
                                )
                                close()
                            }
                        }
                    },
                )
            }
        }
    }
}
