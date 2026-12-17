package dev.oscarsoria.ensayo.domain.model

// "Lidia te invita a Domingo (5 canciones)": todavía no lo ves hasta que aceptes
data class Invitation(
    val setlistId: String,
    val setlistName: String,
    val date: Long?,
    val songCount: Int,
    val ownerName: String,
    // Lo que podrás hacer al aceptar: solo ver o también editar
    val role: MemberRole,
    val createdAt: Long
)
