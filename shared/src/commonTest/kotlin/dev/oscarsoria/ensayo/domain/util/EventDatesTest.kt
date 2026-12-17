package dev.oscarsoria.ensayo.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

class EventDatesTest {

    // Martes 1 de diciembre de 2026
    private val today = LocalDate(2026, 12, 1)
    private val saturday = EventDates.toMillis(LocalDate(2026, 12, 5))

    @Test
    fun `formatea con día de la semana y mes cortos`() {
        assertEquals("Sáb 5 dic", EventDates.format(saturday))
    }

    @Test
    fun `día y mes por separado para la insignia`() {
        assertEquals("5", EventDates.dayOfMonth(saturday))
        assertEquals("dic", EventDates.monthShort(saturday))
    }

    @Test
    fun `ida y vuelta entre fecha y milisegundos`() {
        assertEquals(today, EventDates.toLocalDate(EventDates.todayMillis(today)))
    }

    @Test
    fun `etiqueta relativa`() {
        assertEquals("Hoy", EventDates.relativeLabel(EventDates.toMillis(today), today))
        assertEquals(
            "Mañana",
            EventDates.relativeLabel(EventDates.toMillis(EventDates.plusDays(today, 1)), today)
        )
        assertEquals("En 4 días", EventDates.relativeLabel(saturday, today))
        assertEquals(
            "Ya pasó",
            EventDates.relativeLabel(EventDates.toMillis(EventDates.plusDays(today, -1)), today)
        )
    }

    @Test
    fun `saludo según la hora`() {
        assertEquals("¡Buenos días!", EventDates.greeting(9))
        assertEquals("¡Buenas tardes!", EventDates.greeting(17))
        assertEquals("¡Buenas noches!", EventDates.greeting(23))
        assertEquals("¡Buenas noches!", EventDates.greeting(2))
    }
}
