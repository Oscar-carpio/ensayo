package dev.oscarsoria.ensayo.domain.model

import dev.oscarsoria.ensayo.domain.util.newId
import dev.oscarsoria.ensayo.domain.util.nowMillis

data class Song(
    val id: String = newId(),
    val title: String,
    val artist: String = "",
    val musicalKey: String,
    val bpm: Int? = null,
    val content: String,
    val createdAt: Long = nowMillis()
)
