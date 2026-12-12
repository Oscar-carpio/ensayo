package dev.oscarsoria.ensayo.ui.directo

import dev.oscarsoria.ensayo.domain.live.LiveClientState
import dev.oscarsoria.ensayo.domain.live.LiveConnection
import dev.oscarsoria.ensayo.domain.live.LiveMusician
import dev.oscarsoria.ensayo.domain.live.LiveSession
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveFollowTest {

    private val uno = Song(id = "s1", title = "Uno", musicalKey = "C", content = "")
    private val dos = Song(id = "s2", title = "Dos", musicalKey = "G", content = "")
    private val queue = listOf(SetlistItem(uno, 0, 0), SetlistItem(dos, 1, 0))

    private fun session(
        live: Boolean = true,
        youLead: Boolean = false,
        songId: String? = "s2",
        leaderOnline: Boolean = true,
        canLead: Boolean = false
    ) = LiveSession(
        live = live,
        leaderName = "Ana",
        leaderOnline = leaderOnline,
        songId = songId,
        musicians = listOf(LiveMusician("u1", "Ana", null), LiveMusician("u2", "Pepe", null)),
        youLead = youLead,
        canLead = canLead
    )

    private fun connected(session: LiveSession?) =
        LiveClientState(connection = LiveConnection.CONNECTED, session = session)

    @Test
    fun `siguiendo, salto a la canción del líder`() {
        assertEquals("s2", LiveFollow.target(session(), following = true, queue = queue))
    }

    @Test
    fun `si miro por mi cuenta, no salto`() {
        assertNull(LiveFollow.target(session(), following = false, queue = queue))
    }

    @Test
    fun `si dirijo yo, no me sigo a mí mismo`() {
        assertNull(LiveFollow.target(session(youLead = true), following = true, queue = queue))
    }

    @Test
    fun `canción que no tengo, no salto y aviso`() {
        val otra = session(songId = "s9")
        assertNull(LiveFollow.target(otra, following = true, queue = queue))
        assertTrue(LiveFollow.isMissing(otra, following = true, queue = queue))
        assertFalse(LiveFollow.isMissing(otra, following = true, queue = null))
    }

    @Test
    fun `sin conectar solo se ve el botón En vivo`() {
        val ui = LiveFollow.ui(LiveClientState(), following = true, queue = queue)
        assertEquals(LiveUi(text = null, action = LiveAction.START), ui)
    }

    @Test
    fun `nadie dirige y puedo dirigir`() {
        val ui = LiveFollow.ui(connected(session(live = false, canLead = true)), true, queue)
        assertEquals(LiveAction.LEAD, ui.action)
        assertEquals("Esperando a que alguien dirija…", ui.text)
    }

    @Test
    fun `el líder ve cuántos hay conectados`() {
        val ui = LiveFollow.ui(connected(session(youLead = true)), true, queue)
        assertEquals("Diriges tú · 2 conectados", ui.text)
        assertEquals(LiveAction.END, ui.action)
        assertTrue(ui.onAir)
    }

    @Test
    fun `el seguidor que se ha ido a otra canción puede volver`() {
        val ui = LiveFollow.ui(connected(session()), following = false, queue = queue)
        assertEquals("Ana va por «Dos»", ui.text)
        assertEquals(LiveAction.FOLLOW, ui.action)
    }

    @Test
    fun `si el líder pierde la conexión se avisa`() {
        val ui = LiveFollow.ui(connected(session(leaderOnline = false)), true, queue)
        assertEquals("Ana ha perdido la conexión. Esperando…", ui.text)
    }

    @Test
    fun `reconectando`() {
        val state = LiveClientState(connection = LiveConnection.RECONNECTING, session = session())
        assertEquals("Sin conexión. Reconectando…", LiveFollow.ui(state, true, queue).text)
    }
}
