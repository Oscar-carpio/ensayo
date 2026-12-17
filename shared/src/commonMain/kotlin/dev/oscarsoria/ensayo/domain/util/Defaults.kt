package dev.oscarsoria.ensayo.domain.util

import kotlin.time.Clock
import kotlin.uuid.Uuid

/*
 * Sustitutos multiplataforma de java.util.UUID y System.currentTimeMillis().
 * En commonMain no existe nada de java.*, así que usamos la librería estándar de Kotlin,
 * que funciona igual en Android y en iPhone.
 */

// "3f2c9a1e-...": el mismo formato que UUID.randomUUID().toString()
fun newId(): String = Uuid.random().toString()

// Milisegundos desde 1970, lo mismo que System.currentTimeMillis()
fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()
