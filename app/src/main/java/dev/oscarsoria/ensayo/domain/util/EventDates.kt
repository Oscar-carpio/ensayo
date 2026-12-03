package dev.oscarsoria.ensayo.domain.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

/**
 * Fechas de los eventos. El calendario de Material (DatePicker) devuelve la fecha elegida
 * como "medianoche en UTC" en milisegundos. Trabajamos siempre en UTC para que el día
 * no se mueva por la zona horaria (si no, el sábado 7 podría salir como viernes 6).
 */
object EventDates {
    private val DAYS = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    private val MONTHS = listOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic"
    )

    fun toLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()

    fun toMillis(date: LocalDate): Long =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    // Hoy a medianoche: los eventos con fecha >= esto son "próximos"
    fun todayMillis(today: LocalDate = LocalDate.now()): Long = toMillis(today)

    // "Sáb 7 dic"
    fun format(millis: Long): String {
        val date = toLocalDate(millis)
        val day = DAYS[date.dayOfWeek.value - 1]
        val month = MONTHS[date.monthValue - 1]
        return "$day ${date.dayOfMonth} $month"
    }

    fun dayOfMonth(millis: Long): String = toLocalDate(millis).dayOfMonth.toString()

    fun monthShort(millis: Long): String = MONTHS[toLocalDate(millis).monthValue - 1]

    fun daysUntil(millis: Long, today: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(today, toLocalDate(millis))

    // "Hoy", "Mañana", "En 5 días"
    fun relativeLabel(millis: Long, today: LocalDate = LocalDate.now()): String =
        when (val days = daysUntil(millis, today)) {
            0L -> "Hoy"
            1L -> "Mañana"
            else -> if (days > 1) "En $days días" else "Ya pasó"
        }

    fun greeting(hour: Int): String = when (hour) {
        in 6..13 -> "¡Buenos días!"
        in 14..20 -> "¡Buenas tardes!"
        else -> "¡Buenas noches!"
    }
}
