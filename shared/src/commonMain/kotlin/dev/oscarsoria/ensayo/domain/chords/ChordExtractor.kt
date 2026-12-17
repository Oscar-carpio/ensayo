package dev.oscarsoria.ensayo.domain.chordpro

private val CHORD_TAG = Regex("\\[([^\\]]+)]")

// Acordes distintos de una canción, en el orden en que aparecen por primera vez
fun extractChords(content: String): List<String> = CHORD_TAG.findAll(content)
    .map { it.groupValues[1].trim() }
    .filter { it.isNotEmpty() }
    .distinct()
    .toList()
