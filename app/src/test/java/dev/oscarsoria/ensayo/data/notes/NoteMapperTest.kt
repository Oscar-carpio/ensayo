package dev.oscarsoria.ensayo.data.notes

import dev.oscarsoria.ensayo.data.remote.dto.NoteDto
import dev.oscarsoria.ensayo.domain.model.Avatar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NoteMapperTest {

    private val dto = NoteDto(
        id = "n-1",
        text = "Llevo el capo",
        createdAt = 1_000L,
        authorId = "u-1",
        authorName = "Mario",
        canDelete = true,
        authorAvatar = "FUEGO"
    )

    @Test
    fun `la nota trae el avatar de su autor`() {
        val note = dto.toNote()

        assertEquals("Mario", note.authorName)
        assertEquals(Avatar.FUEGO, note.authorAvatar)
    }

    @Test
    fun `servidor viejo o autor sin avatar dan null`() {
        assertNull(dto.copy(authorAvatar = null).toNote().authorAvatar)
    }
}
