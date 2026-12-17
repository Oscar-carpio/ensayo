package dev.oscarsoria.ensayo.domain.model

// Un setlist de OTRO usuario que te han compartido: solo lectura
data class SharedSetlist(
    val id: String,
    val name: String,
    val date: Long?,
    val ownerName: String,
    val songCount: Int,
    // true = el dueño me ha dado permiso para editarlo
    val canEdit: Boolean = false
)
