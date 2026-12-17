package dev.oscarsoria.ensayo.domain.model

// Tu perfil: cómo te ven los demás músicos.
// avatar = null: todavía no has elegido (se ven tus iniciales)
data class Profile(
    val displayName: String,
    val instruments: Set<Instrument>,
    val avatar: Avatar? = null,
    val bio: String = "",
    val city: String = ""
) {
    companion object {
        // Los mismos límites que las columnas del servidor (V7)
        const val MAX_BIO = 160
        const val MAX_CITY = 60
    }
}

// Qué puede hacer otro músico con un setlist mío
enum class MemberRole {
    // Ver, abrir las canciones y usar el modo directo
    VIEWER,

    // Además: cambiar orden, fecha y quitar canciones
    EDITOR
}

// Otro usuario, tal y como lo devuelve el buscador (sin su email completo).
// Guía 25: también su avatar, su ciudad y su bio (vacías si no las rellenó)
data class Musician(
    val id: String,
    val displayName: String,
    val maskedEmail: String,
    val instruments: Set<Instrument>,
    val avatar: Avatar? = null,
    val city: String = "",
    val bio: String = ""
)

// Un músico con acceso a uno de mis setlists.
// pending = true: le he invitado pero todavía no ha aceptado
data class Member(val musician: Musician, val role: MemberRole, val pending: Boolean = false)
