package com.puntual.agenda.appointments.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppointmentValidatorTest {
    private val now = 1_000_000L

    private fun validate(clients: String = "Ana", start: Long? = now + 1, original: Long? = null) =
        AppointmentValidator.validate(AppointmentInput(clients, start), now, original)

    @Test
    fun emptyClientIsRejected() =
        assertEquals(ValidationErrors(clients = ClientsError.EMPTY), validate(clients = ""))

    @Test
    fun blankClientIsRejected() =
        assertEquals(ValidationErrors(clients = ClientsError.EMPTY), validate(clients = "   "))

    @Test
    fun missingDateIsRejected() =
        assertEquals(ValidationErrors(start = StartError.MISSING), validate(start = null))

    @Test
    fun pastDateIsRejected() =
        assertEquals(ValidationErrors(start = StartError.IN_THE_PAST), validate(start = now - 1))

    @Test
    fun nowCountsAsPast() =
        assertEquals(ValidationErrors(start = StartError.IN_THE_PAST), validate(start = now))

    @Test
    fun unchangedPastDateIsAcceptedWhenEditing() =
        assertTrue(validate(start = now - 500, original = now - 500).isValid)

    @Test
    fun changingToAnotherPastDateIsRejected() =
        assertEquals(StartError.IN_THE_PAST, validate(start = now - 400, original = now - 500).start)

    @Test
    fun allErrorsAreReportedTogether() =
        assertEquals(
            ValidationErrors(ClientsError.EMPTY, StartError.IN_THE_PAST),
            validate(clients = " ", start = now - 1),
        )

    @Test
    fun validInput() = assertTrue(validate().isValid)
}
