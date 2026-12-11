package dev.oscarsoria.ensayo.ui.setlists

import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.MemberRole
import dev.oscarsoria.ensayo.domain.util.EventDates

// La línea pequeña de cada invitación: "De Lidia · 5 canciones · Sáb 7 dic · Podrás editar".
// En un archivo aparte y sin nada de Compose: así se testea fácil
internal fun invitationDetails(invitation: Invitation): String {
    val songs = if (invitation.songCount == 1) "1 canción" else "${invitation.songCount} canciones"
    val parts = mutableListOf("De ${invitation.ownerName}", songs)
    invitation.date?.let { parts += EventDates.format(it) }
    if (invitation.role == MemberRole.EDITOR) parts += "Podrás editar"
    return parts.joinToString(" · ")
}
