package dev.oscarsoria.ensayo.domain.model

// Un setlist con fecha de hoy en adelante, y cuántas canciones lleva
data class UpcomingEvent(val setlist: Setlist, val songCount: Int)
