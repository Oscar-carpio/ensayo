package dev.oscarsoria.ensayo.domain.util

import java.time.Instant
import java.time.ZoneId

/**
 * Cuándo se escribió una nota, en corto: "Ahora mismo", "Hace 5 min", "Hoy, 18:05",
 * "Ayer, 21:30", "7 dic, 10:00" o "7 dic 2025".
 *
 * A diferencia de EventDates (días de calendario en UTC), aquí es un MOMENTO concreto,
 * así que usamos la zona horaria del móvil. now y zone son parámetros para poder testearlo.
 */
object NoteTime {
    private val MONTHS = listOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic"
    )

    fun label(
        createdAt: Long,
        now: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault()
    ): String {
        val minutes = (now - createdAt) / 60_000
        // < 1 también cubre el caso raro de que el reloj del móvil vaya por detrás del servidor
        if (minutes < 1) return "Ahora mismo"
        if (minutes < 60) return "Hace $minutes min"

        val written = Instant.ofEpochMilli(createdAt).atZone(zone)
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val date = written.toLocalDate()
        val time = "${twoDigits(written.hour)}:${twoDigits(written.minute)}"
        val month = MONTHS[date.monthValue - 1]
        return when {
            date == today -> "Hoy, $time"
            date == today.minusDays(1) -> "Ayer, $time"
            date.year == today.year -> "${date.dayOfMonth} $month, $time"
            else -> "${date.dayOfMonth} $month ${date.year}"
        }
    }

    private fun twoDigits(value: Int): String = value.toString().padStart(2, '0')
}
