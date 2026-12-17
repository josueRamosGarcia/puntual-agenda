package com.puntual.agenda.settings.ui

import android.os.Build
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puntual.agenda.R
import com.puntual.agenda.core.ui.components.BigButton
import com.puntual.agenda.core.ui.components.BigButtonStyle
import com.puntual.agenda.core.ui.components.ScreenHeader
import com.puntual.agenda.core.ui.theme.PuntualTheme
import com.puntual.agenda.settings.controller.SettingsUiState
import com.puntual.agenda.settings.controller.SettingsViewModel
import com.puntual.agenda.settings.controller.TestResult
import com.puntual.agenda.settings.service.ExactAlarmStep
import com.puntual.agenda.settings.service.PermissionsStatus
import com.puntual.agenda.settings.service.exactAlarmStep

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onEnableNotifications: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    SettingsContent(
        state = state,
        onEnableNotifications = onEnableNotifications,
        onEnableExactAlarms = {
            when (exactAlarmStep(Build.VERSION.SDK_INT)) {
                ExactAlarmStep.OPEN_EXACT_ALARM_SETTINGS -> context.openExactAlarmSettings()
                ExactAlarmStep.OPEN_APP_SETTINGS -> context.openAppDetails()
            }
        },
        onOpenBatterySettings = { context.openBatterySettings() },
        onOpenAppSettings = { context.openAppDetails() },
        onTestNotification = viewModel::sendTest,
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onEnableNotifications: () -> Unit,
    onEnableExactAlarms: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onTestNotification: () -> Unit,
) {
    val status = state.status
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.title_settings))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingCard(
                title = stringResource(R.string.settings_notifications_title),
                ok = status.notificationsEnabled,
                statusText = stringResource(
                    if (status.notificationsEnabled) R.string.settings_status_on else R.string.settings_status_off,
                ),
                help = stringResource(
                    if (status.notificationsEnabled) R.string.settings_notifications_on else R.string.settings_notifications_off,
                ),
                actionText = stringResource(R.string.settings_action_enable).takeIf { !status.notificationsEnabled },
                actionIcon = Icons.Filled.Notifications,
                onAction = onEnableNotifications,
            )
            SettingCard(
                title = stringResource(R.string.settings_exact_title),
                ok = status.exactAlarmsAllowed,
                statusText = stringResource(
                    if (status.exactAlarmsAllowed) R.string.settings_exact_status_on else R.string.settings_exact_status_off,
                ),
                help = stringResource(
                    if (status.exactAlarmsAllowed) R.string.settings_exact_on else R.string.settings_exact_off,
                ),
                actionText = stringResource(R.string.settings_action_enable).takeIf { !status.exactAlarmsAllowed },
                actionIcon = Icons.Filled.Settings,
                onAction = onEnableExactAlarms,
            )
            SettingCard(
                title = stringResource(R.string.settings_battery_title),
                ok = status.ignoringBatteryOptimizations,
                statusText = stringResource(
                    if (status.ignoringBatteryOptimizations) {
                        R.string.settings_battery_status_on
                    } else {
                        R.string.settings_battery_status_off
                    },
                ),
                help = stringResource(R.string.settings_battery_help),
                actionText = stringResource(R.string.settings_battery_action),
                actionIcon = Icons.Filled.Settings,
                onAction = onOpenBatterySettings,
                actionStyle = BigButtonStyle.SECONDARY,
            )
            SettingCard(
                title = stringResource(R.string.settings_closed_title),
                ok = null,
                help = stringResource(R.string.settings_closed_help),
                actionText = stringResource(R.string.settings_closed_action),
                actionIcon = Icons.Filled.Settings,
                onAction = onOpenAppSettings,
                actionStyle = BigButtonStyle.SECONDARY,
            )
            SettingCard(
                title = stringResource(R.string.settings_test_title),
                ok = null,
                help = stringResource(R.string.settings_test_help),
                actionText = stringResource(R.string.settings_test_action),
                actionIcon = Icons.Filled.PlayArrow,
                onAction = onTestNotification,
                actionStyle = BigButtonStyle.SECONDARY,
                footnote = when (state.testResult) {
                    TestResult.SHOWN -> stringResource(R.string.settings_test_shown)
                    TestResult.BLOCKED -> stringResource(R.string.settings_test_blocked)
                    null -> null
                },
            )
            Text(
                text = stringResource(R.string.settings_version, status.versionName),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }
    }
}

/**
 * Tarjeta de un ajuste: título, estado (icono + texto, nunca solo color),
 * explicación y un botón grande. [ok] null = no tiene estado (la prueba).
 */
@Composable
private fun SettingCard(
    title: String,
    ok: Boolean?,
    help: String,
    actionText: String?,
    actionIcon: ImageVector,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    statusText: String = "",
    actionStyle: BigButtonStyle = BigButtonStyle.PRIMARY,
    footnote: String? = null,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // TalkBack lee el título y el estado juntos: "Notificaciones, Activadas".
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                if (ok != null) {
                    val color = if (ok) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            if (ok) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(statusText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = color)
                    }
                }
            }
            Text(help, style = MaterialTheme.typography.bodyLarge)
            if (actionText != null) {
                BigButton(
                    text = actionText,
                    icon = actionIcon,
                    onClick = onAction,
                    style = actionStyle,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (footnote != null) {
                Text(footnote, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun previewState(
    notifications: Boolean,
    exact: Boolean,
    testResult: TestResult? = null,
) = SettingsUiState(
    status = PermissionsStatus(
        notificationsEnabled = notifications,
        needsRuntimeNotificationPermission = true,
        notificationsExplained = true,
        notificationPermissionAsked = true,
        exactAlarmsAllowed = exact,
        ignoringBatteryOptimizations = false,
        versionName = "1.0",
    ),
    showNotificationExplanation = false,
    testResult = testResult,
)

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun SettingsAllGoodPreview() {
    PuntualTheme { SettingsContent(previewState(true, true, TestResult.SHOWN), {}, {}, {}, {}, {}) }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun SettingsWithProblemsPreview() {
    PuntualTheme { SettingsContent(previewState(false, false, TestResult.BLOCKED), {}, {}, {}, {}, {}) }
}
