package dev.oscarsoria.ensayo.data.sync

import dev.oscarsoria.ensayo.data.local.SetlistEntity
import dev.oscarsoria.ensayo.data.local.SetlistSongEntity
import dev.oscarsoria.ensayo.data.local.SongEntity
import dev.oscarsoria.ensayo.data.remote.dto.SongDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncMappersTest {

    @Test
    fun `un cambio local pendiente no se pisa con lo del servidor`() {
        assertFalse(shouldApplyRemote(localPending = true))
        assertTrue(shouldApplyRemote(localPending = false))
        assertTrue(shouldApplyRemote(localPending = null))
    }

    @Test
    fun `una cancion del servidor sin artista queda con artista vacio y sin pendiente`() {
        val dto = SongDto(
            id = "song-1",
            title = "Amazing Grace",
            artist = null,
            musicalKey = "G",
            content = "[G]Amazing",
            createdAt = 1L,
            updatedAt = 2L
        )

        val entity = dto.toEntity()

        assertEquals("", entity.artist)
        assertFalse(entity.pendingSync)
        assertEquals(2L, entity.updatedAt)
    }

    @Test
    fun `al subir una cancion el artista vacio y el bpm cero se mandan como null`() {
        val song = SongEntity(title = "Holy", artist = "", musicalKey = "D", bpm = 0, content = "")

        val dto = song.toRequestDto()

        assertNull(dto.artist)
        assertNull(dto.bpm)
    }

    @Test
    fun `al subir un setlist las canciones van ordenadas y con semitonos validos`() {
        val setlist = SetlistEntity(id = "set-1", name = "Domingo")
        val items = listOf(
            SetlistSongEntity("set-1", "b", position = 1, semitones = 15),
            SetlistSongEntity("set-1", "a", position = 0, semitones = -2)
        )

        val dto = setlist.toRequestDto(items)

        assertEquals(listOf("a", "b"), dto.items.map { it.songId })
        assertEquals(listOf(-2, 11), dto.items.map { it.semitones })
    }
}
