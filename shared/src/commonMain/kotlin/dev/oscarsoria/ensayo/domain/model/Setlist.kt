package dev.oscarsoria.ensayo.domain.model

import dev.oscarsoria.ensayo.domain.util.newId
import dev.oscarsoria.ensayo.domain.util.nowMillis

data class Setlist(
    val id: String = newId(),
    val name: String,
    val date: Long? = null,
    val createdAt: Long = nowMillis()
)
