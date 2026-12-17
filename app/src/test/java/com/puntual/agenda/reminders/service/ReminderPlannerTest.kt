package com.puntual.agenda.reminders.service

import com.puntual.agenda.reminders.entity.ReminderOffset.HOURS_1
import com.puntual.agenda.reminders.entity.ReminderOffset.HOURS_12
import com.puntual.agenda.reminders.entity.ReminderOffset.HOURS_24
import com.puntual.agenda.reminders.entity.ReminderOffset.HOURS_3
import com.puntual.agenda.reminders.entity.ReminderOffset.MINUTES_10
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderPlannerTest {
    private val now = 1_800_000_000_000L
    private val minute = 60_000L
    private val hour = 60 * minute

    private fun offsetsFor(timeUntilStart: Long) =
        ReminderPlanner.plan(now + timeUntilStart, now).map { it.offset }

    @Test
    fun in30HoursThereAreFive() =
        assertEquals(listOf(HOURS_24, HOURS_12, HOURS_3, HOURS_1, MINUTES_10), offsetsFor(30 * hour))

    @Test
    fun in5HoursThereAreThree() =
        assertEquals(listOf(HOURS_3, HOURS_1, MINUTES_10), offsetsFor(5 * hour))

    @Test
    fun in2HoursThereAreTwo() = assertEquals(listOf(HOURS_1, MINUTES_10), offsetsFor(2 * hour))

    @Test
    fun in30MinutesThereIsOne() = assertEquals(listOf(MINUTES_10), offsetsFor(30 * minute))

    @Test
    fun in5MinutesThereAreNone() = assertEquals(emptyList<Any>(), offsetsFor(5 * minute))

    @Test
    fun triggerExactlyNowIsExcluded() {
        assertEquals(emptyList<Any>(), offsetsFor(10 * minute))
        assertEquals(listOf(MINUTES_10), offsetsFor(10 * minute + 1))
        assertEquals(listOf(MINUTES_10), offsetsFor(hour))
    }

    @Test
    fun resultIsSortedByTriggerTime() {
        val triggers = ReminderPlanner.plan(now + 30 * hour, now).map { it.triggerAtMillis }
        assertEquals(triggers.sorted(), triggers)
        assertEquals(now + 6 * hour, triggers.first())
        assertEquals(now + 30 * hour - 10 * minute, triggers.last())
    }
}
