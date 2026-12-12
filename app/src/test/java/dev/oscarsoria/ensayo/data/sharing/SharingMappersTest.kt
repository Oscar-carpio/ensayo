package dev.oscarsoria.ensayo.data.sharing

import dev.oscarsoria.ensayo.data.remote.dto.InvitationDto
import dev.oscarsoria.ensayo.data.remote.dto.MemberDto
import dev.oscarsoria.ensayo.data.remote.dto.ProfileDto
import dev.oscarsoria.ensayo.data.remote.dto.SharedSetlistDto
import dev.oscarsoria.ensayo.data.remote.dto.SharedSongDto
import dev.oscarsoria.ensayo.data.remote.dto.SongDto
import dev.oscarsoria.ensayo.data.remote.dto.UserSummaryDto
import dev.oscarsoria.ensayo.domain.model.Avatar
import dev.oscarsoria.ensayo.domain.model.Instrument
import dev.oscarsoria.ensayo.domain.model.MemberRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SharingMappersTest {

    private val lidia = UserSummaryDto("u-1", "Lidia", "li***@x.com", listOf("VOZ", "GUITARRA"))

    private val dto = SharedSetlistDto(
        id = "set-1",
        name = "Domingo",
        date = 1_000L,
        updatedAt = 2_000L,
        owner = lidia,
        songs = listOf(
            SharedSongDto(0, 2, song("s-2", "How Great", artist = null)),
            SharedSongDto(1, 0, song("s-1", "Amazing Grace", artist = "John Newton"))
        )
    )

    @Test
    fun `los instrumentos desconocidos se ignoran`() {
        assertEquals(
            setOf(Instrument.VOZ, Instrument.BAJO),
            parseInstruments(listOf("VOZ", "KAZOO", "BAJO"))
        )
    }

    @Test
    fun `los instrumentos se mandan siempre en el mismo orden`() {
        assertEquals(
            listOf("VOZ", "BAJO"),
            setOf(Instrument.BAJO, Instrument.VOZ).toNames()
        )
    }

    @Test
    fun `el setlist compartido guarda el nombre del dueno y cuantas canciones tiene`() {
        val entity = dto.toEntity()

        assertEquals("Lidia", entity.ownerName)
        assertEquals(2, entity.songCount)
        assertEquals(1_000L, entity.date)
    }

    @Test
    fun `cada cancion se copia con su posicion, su tono y el artista vacio si no hay`() {
        val songs = dto.toSongEntities()

        assertEquals(listOf("s-2", "s-1"), songs.map { it.songId })
        assertEquals(listOf("set-1", "set-1"), songs.map { it.setlistId })
        assertEquals(2, songs[0].semitones)
        assertEquals("", songs[0].artist)
        assertEquals("John Newton", songs[1].artist)
    }

    @Test
    fun `de Room al dominio`() {
        val item = dto.toSongEntities().first().toItem()

        assertEquals("s-2", item.song.id)
        assertEquals("How Great", item.song.title)
        assertEquals(2, item.semitones)
        assertEquals("Domingo", dto.toEntity().toDomain().name)
    }

    @Test
    fun `solo con rol EDITOR se puede editar`() {
        assertFalse(dto.toEntity().canEdit)
        assertTrue(dto.copy(myRole = "EDITOR").toEntity().canEdit)
        assertTrue(dto.copy(myRole = "EDITOR").toEntity().toDomain().canEdit)
        // Un rol que esta versión no conoce no da permisos de más
        assertEquals(MemberRole.VIEWER, parseRole("ADMIN"))
    }

    @Test
    fun `miembro del servidor con su rol`() {
        val member = MemberDto("u-2", "Mario", "ma***@x.com", listOf("BAJO"), "EDITOR").toMember()

        assertEquals("Mario", member.musician.displayName)
        assertEquals(MemberRole.EDITOR, member.role)
        assertFalse(member.pending)
    }

    @Test
    fun `miembro pendiente de aceptar`() {
        val member = MemberDto("u-2", "Mario", "ma***@x.com", pending = true).toMember()

        assertTrue(member.pending)
        assertEquals(MemberRole.VIEWER, member.role)
    }

    @Test
    fun `invitacion del servidor con el nombre del dueno y el rol`() {
        val invitation = InvitationDto(
            setlistId = "set-1",
            setlistName = "Domingo",
            date = 1_000L,
            songCount = 5,
            owner = lidia,
            role = "EDITOR",
            createdAt = 3_000L
        ).toInvitation()

        assertEquals("set-1", invitation.setlistId)
        assertEquals("Domingo", invitation.setlistName)
        assertEquals("Lidia", invitation.ownerName)
        assertEquals(5, invitation.songCount)
        assertEquals(MemberRole.EDITOR, invitation.role)
    }

    @Test
    fun `usuario del servidor a musico`() {
        val musician = lidia.toMusician()

        assertEquals("Lidia", musician.displayName)
        assertEquals("li***@x.com", musician.maskedEmail)
        assertEquals(setOf(Instrument.VOZ, Instrument.GUITARRA), musician.instruments)
    }

    // ---------- Guía 25: avatar, ciudad y bio ----------

    @Test
    fun `el musico trae su avatar, su ciudad y su bio`() {
        val musician = lidia.copy(avatar = "MICRO", city = "Sevilla", bio = "Canto").toMusician()

        assertEquals(Avatar.MICRO, musician.avatar)
        assertEquals("Sevilla", musician.city)
        assertEquals("Canto", musician.bio)
    }

    @Test
    fun `sin avatar o servidor viejo el musico queda sin avatar y con textos vacios`() {
        val musician = lidia.toMusician()

        assertNull(musician.avatar)
        assertEquals("", musician.city)
        assertEquals("", musician.bio)
    }

    @Test
    fun `el miembro tambien trae su avatar`() {
        val member = MemberDto("u-2", "Mario", "ma***@x.com", avatar = "PIANO", city = "Cádiz")
            .toMember()

        assertEquals(Avatar.PIANO, member.musician.avatar)
        assertEquals("Cádiz", member.musician.city)
    }

    @Test
    fun `mi perfil del servidor con avatar desconocido se queda sin avatar`() {
        val profile = ProfileDto(
            id = "u-1",
            email = "carpio@x.com",
            displayName = "Carpio",
            instruments = listOf("BAJO"),
            avatar = "DRAGON",
            bio = null,
            city = "Madrid"
        ).toProfile()

        assertNull(profile.avatar)
        assertEquals("", profile.bio)
        assertEquals("Madrid", profile.city)
        assertEquals(setOf(Instrument.BAJO), profile.instruments)
    }

    private fun song(id: String, title: String, artist: String?) = SongDto(
        id = id,
        title = title,
        artist = artist,
        musicalKey = "G",
        content = "[G]$title",
        createdAt = 0L,
        updatedAt = 0L
    )
}
