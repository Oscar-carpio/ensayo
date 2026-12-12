package dev.oscarsoria.ensayo.domain.model

// Una nota del tablón de un setlist. canDelete lo decide el servidor:
// true si la escribiste tú o si el setlist es tuyo
data class SetlistNote(
    val id: String,
    val text: String,
    val createdAt: Long,
    val authorName: String,
    val canDelete: Boolean,
    // Guía 25: el avatar del autor (null = se ven sus iniciales)
    val authorAvatar: Avatar? = null
)
