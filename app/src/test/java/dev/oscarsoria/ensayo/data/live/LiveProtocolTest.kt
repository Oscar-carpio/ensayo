package dev.oscarsoria.ensayo.data.live

import dev.oscarsoria.ensayo.domain.model.Avatar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveProtocolTest {

    private val protocol = LiveProtocol()

    @Test
    fun `las órdenes salen con el formato que espera el servidor`() {
        assertEquals("""{"type":"START","songId":"s1"}""", protocol.start("s1"))
        assertEquals("""{"type":"GOTO","songId":"s2"}""", protocol.goTo("s2"))
        assertEquals("""{"type":"END"}""", protocol.end())
    }

    @Test
    fun `lee un estado completo`() {
        // Copiado de lo que manda el servidor de verdad
        val text = """
            {"type":"STATE","setlistId":"x","live":true,"leaderId":"u1","leaderName":"Ana",
             "leaderOnline":true,"songId":"s1","startedAt":1765569600000,
             "musicians":[{"id":"u1","name":"Ana","avatar":"MICRO"},{"id":"u2","name":"Pepe","avatar":null}],
             "youLead":false,"canLead":false}
        """.trimIndent()

        val state = protocol.decode(text) as LiveIncoming.State

        assertTrue(state.session.live)
        assertEquals("Ana", state.session.leaderName)
        assertEquals("s1", state.session.songId)
        assertEquals(Avatar.MICRO, state.session.musicians[0].avatar)
        assertNull(state.session.musicians[1].avatar)
        assertFalse(state.session.youLead)
    }

    @Test
    fun `lee un error`() {
        val error = protocol.decode("""{"type":"ERROR","message":"Solo el líder"}""")

        assertEquals(LiveIncoming.Error("Solo el líder"), error)
    }

    @Test
    fun `lo que no entiende lo ignora sin romperse`() {
        assertNull(protocol.decode("esto no es json"))
        assertNull(protocol.decode("""{"type":"NUEVO_EN_V2"}"""))
        // Campos nuevos del servidor: no pasa nada
        val state = protocol.decode("""{"type":"STATE","live":false,"tempo":120}""")
        assertTrue(state is LiveIncoming.State)
    }
}
