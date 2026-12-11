package dev.oscarsoria.ensayo.domain.model

// Tu perfil: cómo te ven los demás músicos
data class Profile(val displayName: String, val instruments: Set<Instrument>)

// Qué puede hacer otro músico con un setlist mío
enum class MemberRole {
    // Ver, abrir las canciones y usar el modo directo
    VIEWER,

    // Además: cambiar orden, fecha y quitar canciones
    EDITOR
}

// Otro usuario, tal y como lo devuelve el buscador (sin su email completo)
data class Musician(
    val id: String,
    val displayName: String,
    val maskedEmail: String,
    val instruments: Set<Instrument>
)

// Un músico con acceso a uno de mis setlists.
// pending = true: le he invitado pero todavía no ha aceptado
data class Member(val musician: Musician, val role: MemberRole, val pending: Boolean = false)
