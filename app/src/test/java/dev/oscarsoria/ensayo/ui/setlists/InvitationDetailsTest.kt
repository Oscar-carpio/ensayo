package dev.oscarsoria.ensayo.ui.setlists

import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.MemberRole
import dev.oscarsoria.ensayo.domain.util.EventDates
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class InvitationDetailsTest {

    private val domingo = Invitation(
        setlistId = "s1",
        setlistName = "Domingo",
        date = null,
        songCount = 5,
        ownerName = "Lidia",
        role = MemberRole.VIEWER,
        createdAt = 0L
    )

    @Test
    fun `lector sin fecha`() {
        assertEquals("De Lidia · 5 canciones", invitationDetails(domingo))
    }

    @Test
    fun `una sola cancion, con fecha y como editor`() {
        // Sábado 5 de diciembre de 2026
        val date = EventDates.toMillis(LocalDate(2026, 12, 5))
        val invitation = domingo.copy(songCount = 1, date = date, role = MemberRole.EDITOR)

        assertEquals(
            "De Lidia · 1 canción · Sáb 5 dic · Podrás editar",
            invitationDetails(invitation)
        )
    }
}
