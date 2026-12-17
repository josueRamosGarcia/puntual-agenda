package com.puntual.agenda.appointments.controller

import com.puntual.agenda.appointments.entity.Appointment
import org.junit.Assert.assertEquals
import org.junit.Test

class AppointmentSearchTest {
    private fun appointment(id: Int, clients: String, situation: String = "") = Appointment(
        id = id,
        clients = clients,
        startAtMillis = 0,
        situation = situation,
        createdAtMillis = 0,
        updatedAtMillis = 0,
    )

    private val ana = appointment(1, "Ana López y Luis Pérez", "Esperando documentos")
    private val jose = appointment(2, "José Martínez", "Firma de contrato")
    private val all = listOf(ana, jose)

    private fun ids(query: String) = filterAppointments(all, query).map { it.id }

    @Test
    fun emptyOrBlankQueryKeepsEverything() {
        assertEquals(listOf(1, 2), ids(""))
        assertEquals(listOf(1, 2), ids("   "))
    }

    @Test
    fun findsByClientIgnoringCaseAndAccents() {
        assertEquals(listOf(2), ids("jose"))
        assertEquals(listOf(2), ids("JOSÉ"))
        assertEquals(listOf(1), ids("lopez"))
    }

    @Test
    fun findsASecondClientInTheSameAppointment() {
        assertEquals(listOf(1), ids("perez"))
    }

    @Test
    fun findsBySituation() {
        assertEquals(listOf(2), ids("contrato"))
        assertEquals(listOf(1), ids("documentos"))
    }

    @Test
    fun allWordsMustMatch() {
        assertEquals(listOf(1), ids("ana documentos"))
        assertEquals(emptyList<Int>(), ids("ana contrato"))
    }

    @Test
    fun partialWordsMatch() {
        assertEquals(listOf(2), ids("mart"))
    }

    @Test
    fun noMatchGivesAnEmptyList() {
        assertEquals(emptyList<Int>(), ids("xyz"))
    }
}
