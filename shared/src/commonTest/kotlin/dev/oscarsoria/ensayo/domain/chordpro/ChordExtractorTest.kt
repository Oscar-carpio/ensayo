package dev.oscarsoria.ensayo.domain.chordpro

import kotlin.test.Test
import kotlin.test.assertEquals

class ChordExtractorTest {

    @Test
    fun `saca los acordes sin repetir y en orden`() {
        val content = "[G]Sublime [D]gracia\n[Em]del Se[C]ñor, [G]que a [D]mí"
        assertEquals(listOf("G", "D", "Em", "C"), extractChords(content))
    }

    @Test
    fun `una canción sin acordes devuelve una lista vacía`() {
        assertEquals(emptyList<String>(), extractChords("Solo letra"))
    }
}
