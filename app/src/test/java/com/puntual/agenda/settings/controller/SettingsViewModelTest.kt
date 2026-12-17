package com.puntual.agenda.settings.controller

import com.puntual.agenda.settings.service.PermissionsStatus
import com.puntual.agenda.settings.service.PermissionsStatusService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Servicio de permisos en memoria: los tests cambian [notificationsEnabled] como si fuera el teléfono. */
private class FakePermissionsStatusService(
    var notificationsEnabled: Boolean = false,
    private val runtimePermission: Boolean = true,
) : PermissionsStatusService {
    var explained = false
    var asked = false

    override fun status() = PermissionsStatus(
        notificationsEnabled = notificationsEnabled,
        needsRuntimeNotificationPermission = runtimePermission,
        notificationsExplained = explained,
        notificationPermissionAsked = asked,
        exactAlarmsAllowed = true,
        ignoringBatteryOptimizations = false,
        versionName = "1.0",
    )

    override fun markNotificationsExplained() {
        explained = true
    }

    override fun markNotificationPermissionAsked() {
        asked = true
    }
}

class SettingsViewModelTest {
    private val permissions = FakePermissionsStatusService()
    private var testShown = true

    private fun viewModel() = SettingsViewModel(permissions) { testShown }

    @Test
    fun firstTimeWithNotificationsOffExplainsBeforeAsking() {
        assertTrue(viewModel().uiState.value.showNotificationExplanation)
    }

    @Test
    fun noExplanationWhenNotificationsAreAlreadyOn() {
        permissions.notificationsEnabled = true
        assertFalse(viewModel().uiState.value.showNotificationExplanation)
    }

    @Test
    fun noExplanationBeforeAndroid13() {
        val old = FakePermissionsStatusService(runtimePermission = false)
        assertFalse(SettingsViewModel(old) { true }.uiState.value.showNotificationExplanation)
    }

    @Test
    fun acceptingTheExplanationHidesItAndRequestingRemembersTheAsk() {
        val vm = viewModel()
        vm.explanationAccepted()
        assertFalse(vm.uiState.value.showNotificationExplanation)
        assertTrue(permissions.explained)
        // Todavía no se lanzó el diálogo del sistema.
        assertFalse(vm.uiState.value.status.notificationPermissionAsked)

        vm.permissionRequested()
        assertTrue(vm.uiState.value.status.notificationPermissionAsked)
    }

    @Test
    fun decliningTheExplanationDoesNotAskTheSystemAndNeverRepeats() {
        val vm = viewModel()
        vm.explanationDismissed()
        assertFalse(vm.uiState.value.showNotificationExplanation)
        assertFalse(permissions.asked)
        // El aviso de la pantalla "Citas" sigue disponible porque las notificaciones siguen apagadas.
        assertFalse(vm.uiState.value.status.notificationsEnabled)
        // Una app nueva con las mismas banderas tampoco vuelve a explicar.
        assertFalse(viewModel().uiState.value.showNotificationExplanation)
    }

    @Test
    fun refreshPicksUpPermissionsGrantedInSystemSettings() {
        val vm = viewModel()
        assertFalse(vm.uiState.value.status.notificationsEnabled)
        permissions.notificationsEnabled = true
        vm.refresh()
        assertTrue(vm.uiState.value.status.notificationsEnabled)
    }

    @Test
    fun testNotificationReportsWhetherItWasShown() {
        val vm = viewModel()
        assertNull(vm.uiState.value.testResult)
        vm.sendTest()
        assertEquals(TestResult.SHOWN, vm.uiState.value.testResult)

        testShown = false
        vm.sendTest()
        assertEquals(TestResult.BLOCKED, vm.uiState.value.testResult)
    }

    @Test
    fun testResultSurvivesARefresh() {
        val vm = viewModel()
        vm.sendTest()
        vm.refresh()
        assertEquals(TestResult.SHOWN, vm.uiState.value.testResult)
    }

    @Test
    fun aFailingTestNotificationIsReportedAsBlocked() {
        val vm = SettingsViewModel(permissions) { error("fallo del sistema") }
        vm.sendTest()
        assertEquals(TestResult.BLOCKED, vm.uiState.value.testResult)
    }
}
