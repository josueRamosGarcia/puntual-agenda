package com.puntual.agenda.appointments.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.puntual.agenda.R
import com.puntual.agenda.core.ui.components.PlaceholderScreen

// Pantallas provisionales de citas. Se construyen de verdad en la Fase 4.

@Composable
fun AppointmentListScreen() = PlaceholderScreen(stringResource(R.string.title_appointments))

@Composable
fun DoneAppointmentsScreen() = PlaceholderScreen(stringResource(R.string.title_done))

@Composable
fun NewAppointmentScreen() = PlaceholderScreen(stringResource(R.string.title_new_appointment))

@Composable
fun AppointmentDetailScreen() = PlaceholderScreen(stringResource(R.string.title_appointment_detail))

@Composable
fun EditAppointmentScreen() = PlaceholderScreen(stringResource(R.string.title_edit_appointment))
