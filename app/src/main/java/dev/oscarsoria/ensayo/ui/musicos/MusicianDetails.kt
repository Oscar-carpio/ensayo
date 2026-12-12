package dev.oscarsoria.ensayo.ui.musicos

import dev.oscarsoria.ensayo.domain.model.Musician
import dev.oscarsoria.ensayo.domain.model.labels

// La línea gris debajo del nombre: "Voz · Guitarra — Sevilla — ca***@gmail.com".
// Lo que esté vacío no sale (sin " —  — " raros)
internal fun musicianDetails(musician: Musician): String =
    listOf(musician.instruments.labels(), musician.city.trim(), musician.maskedEmail)
        .filter { it.isNotEmpty() }
        .joinToString(" — ")
