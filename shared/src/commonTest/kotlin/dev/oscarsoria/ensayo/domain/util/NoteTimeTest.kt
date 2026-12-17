package dev.oscarsoria.ensayo.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

class NoteTimeTest {

    private val madrid = TimeZone.of("Europe/Madrid")

    // "Ahora" fijo: jueves 11 de diciembre de 2026 a las 18:30 en Madrid
    private val now = millis(2026, 12, 11, 18, 30)

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        LocalDateTime(year, month, day, hour, minute).toInstant(madrid).toEpochMilliseconds()

    private fun label(createdAt: Long) = NoteTime.label(createdAt, now, madrid)

    @Test
    fun `menos de un minuto es ahora mismo`() {
        assertEquals("Ahora mismo", label(now - 30_000))
        // Reloj del móvil por detrás del servidor: la nota parece del futuro
        assertEquals("Ahora mismo", label(now + 60_000))
    }

    @Test
    fun `menos de una hora en minutos`() {
        assertEquals("Hace 5 min", label(now - 5 * 60_000))
        assertEquals("Hace 59 min", label(now - 59 * 60_000))
    }

    @Test
    fun `hoy y ayer con la hora`() {
        assertEquals("Hoy, 09:05", label(millis(2026, 12, 11, 9, 5)))
        assertEquals("Ayer, 21:30", label(millis(2026, 12, 10, 21, 30)))
    }

    @Test
    fun `este año con dia y mes y otro año sin hora`() {
        assertEquals("7 dic, 10:00", label(millis(2026, 12, 7, 10, 0)))
        assertEquals("1 ene, 00:15", label(millis(2026, 1, 1, 0, 15)))
        assertEquals("24 dic 2025", label(millis(2025, 12, 24, 20, 0)))
    }
}
