package dev.oscarsoria.ensayo.domain.util

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

/**
 * Fechas de los eventos. El calendario de Material (DatePicker) devuelve la fecha elegida
 * como "medianoche en UTC" en milisegundos. Trabajamos siempre en UTC para que el día
 * no se mueva por la zona horaria (si no, el sábado 7 podría salir como viernes 6).
 *
 * Usa kotlinx-datetime (multiplataforma) en vez de java.time.
 */
object EventDates {
    private val DAYS = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    private val MONTHS =
        listOf(
            "ene",
            "feb",
            "mar",
            "abr",
            "may",
            "jun",
            "jul",
            "ago",
            "sep",
            "oct",
            "nov",
            "dic"
        )

    // Hoy según la zona horaria del móvil (lo que antes era LocalDate.now())
    fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

    fun toLocalDate(millis: Long): LocalDate =
        Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date

    fun toMillis(date: LocalDate): Long = date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

    // Hoy a medianoche: los eventos con fecha >= esto son "próximos"
    fun todayMillis(today: LocalDate = today()): Long = toMillis(today)

    // "Sáb 7 dic"
    fun format(millis: Long): String {
        val date = toLocalDate(millis)
        val day = DAYS[date.dayOfWeek.isoDayNumber - 1]
        val month = MONTHS[date.month.number - 1]
        return "$day ${date.day} $month"
    }

    fun dayOfMonth(millis: Long): String = toLocalDate(millis).day.toString()

    fun monthShort(millis: Long): String = MONTHS[toLocalDate(millis).month.number - 1]

    fun daysUntil(millis: Long, today: LocalDate = today()): Long =
        today.daysUntil(toLocalDate(millis)).toLong()

    // "Hoy", "Mañana", "En 5 días"
    fun relativeLabel(millis: Long, today: LocalDate = today()): String =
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

    // Para sumar o restar días en los tests y en la pantalla de inicio
    fun plusDays(date: LocalDate, days: Int): LocalDate = date.plus(days, DateTimeUnit.DAY)
}
