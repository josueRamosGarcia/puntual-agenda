package com.puntual.agenda.settings.service

import org.junit.Assert.assertEquals
import org.junit.Test

class PermissionStepsTest {
    @Test
    fun beforeAndroid13NotificationsAreAlwaysOpenedInSettings() {
        assertEquals(NotificationStep.OPEN_SETTINGS, notificationStep(32, permissionAsked = false, shouldShowRationale = false))
        assertEquals(NotificationStep.OPEN_SETTINGS, notificationStep(29, permissionAsked = true, shouldShowRationale = true))
    }

    @Test
    fun firstTimeOnAndroid13TheSystemDialogIsRequested() {
        assertEquals(NotificationStep.REQUEST_PERMISSION, notificationStep(33, permissionAsked = false, shouldShowRationale = false))
    }

    @Test
    fun afterOneDenialTheDialogCanBeRequestedAgain() {
        assertEquals(NotificationStep.REQUEST_PERMISSION, notificationStep(34, permissionAsked = true, shouldShowRationale = true))
    }

    @Test
    fun afterTheSystemStopsAskingWeOpenSettings() {
        assertEquals(NotificationStep.OPEN_SETTINGS, notificationStep(37, permissionAsked = true, shouldShowRationale = false))
    }

    @Test
    fun exactAlarmScreenExistsOnlyOnAndroid12And12L() {
        assertEquals(ExactAlarmStep.OPEN_APP_SETTINGS, exactAlarmStep(30))
        assertEquals(ExactAlarmStep.OPEN_EXACT_ALARM_SETTINGS, exactAlarmStep(31))
        assertEquals(ExactAlarmStep.OPEN_EXACT_ALARM_SETTINGS, exactAlarmStep(32))
        assertEquals(ExactAlarmStep.OPEN_APP_SETTINGS, exactAlarmStep(33))
        assertEquals(ExactAlarmStep.OPEN_APP_SETTINGS, exactAlarmStep(37))
    }
}
