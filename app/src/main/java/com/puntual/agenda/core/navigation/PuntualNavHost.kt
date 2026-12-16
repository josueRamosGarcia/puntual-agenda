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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.puntual.agenda.R
import com.puntual.agenda.appointments.ui.AppointmentDetailScreen
import com.puntual.agenda.appointments.ui.AppointmentListScreen
import com.puntual.agenda.appointments.ui.DoneAppointmentsScreen
import com.puntual.agenda.appointments.ui.EditAppointmentScreen
import com.puntual.agenda.appointments.ui.NewAppointmentScreen
import com.puntual.agenda.settings.ui.SettingsScreen

private enum class Tab(val route: String, @param:StringRes val label: Int, val icon: ImageVector) {
    APPOINTMENTS(Routes.APPOINTMENTS, R.string.tab_appointments, Icons.Filled.DateRange),
    DONE(Routes.DONE, R.string.tab_done, Icons.Filled.CheckCircle),
    SETTINGS(Routes.SETTINGS, R.string.tab_settings, Icons.Filled.Settings),
}

/** Contiene todas las pantallas y la barra inferior con las 3 pestañas. */
@Composable
fun PuntualNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    // La barra inferior solo se muestra en las pantallas principales.
    val showBottomBar = destination == null || Tab.entries.any { it.route == destination.route }

    Scaffold(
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
            composable(Routes.APPOINTMENTS) { AppointmentListScreen() }
            composable(Routes.DONE) { DoneAppointmentsScreen() }
            composable(Routes.SETTINGS) { SettingsScreen() }
            composable(Routes.NEW_APPOINTMENT) { NewAppointmentScreen() }
            composable(Routes.APPOINTMENT_DETAIL, arguments = idArgument) { AppointmentDetailScreen() }
            composable(Routes.EDIT_APPOINTMENT, arguments = idArgument) { EditAppointmentScreen() }
        }
    }
}
