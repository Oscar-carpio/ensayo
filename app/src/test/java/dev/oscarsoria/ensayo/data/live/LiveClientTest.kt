package dev.oscarsoria.ensayo.data.live

import dev.oscarsoria.ensayo.domain.live.LiveConnection
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LiveClientTest {

    private val socket = FakeLiveSocket()

    private fun TestScope.client() = LiveClient("setlist-1", socket, backgroundScope)

    // Simula lo que haría OkHttp y deja que el cliente lo procese
    private fun TestScope.serverSays(text: String) {
        socket.listener.onMessage(text)
        runCurrent()
    }

    private fun TestScope.opened() {
        socket.listener.onOpen()
        runCurrent()
    }

    private fun state(
        live: Boolean,
        youLead: Boolean = false,
        canLead: Boolean = true,
        songId: String? = null
    ) = """{"type":"STATE","live":$live,"leaderName":"Ana","leaderOnline":true,""" +
        """"songId":${songId?.let { "\"$it\"" }},"youLead":$youLead,"canLead":$canLead}"""

    @Test
    fun `conectar abre el socket y pasa a conectado`() = runTest {
        val client = client()
        client.connect()
        assertEquals(LiveConnection.CONNECTING, client.state.value.connection)

        opened()

        assertEquals(1, socket.opens)
        assertEquals(LiveConnection.CONNECTED, client.state.value.connection)
    }

    @Test
    fun `si nadie dirige y puedo, dirijo con la canción que tenía`() = runTest {
        val client = client()
        client.connect(autoLeadSongId = "s1")
        opened()

        serverSays(state(live = false, canLead = true))

        assertEquals(listOf("""{"type":"START","songId":"s1"}"""), socket.sent)
    }

    @Test
    fun `si ya dirige otro, no intento quitarle el mando`() = runTest {
        val client = client()
        client.connect(autoLeadSongId = "s1")
        opened()

        serverSays(state(live = true, youLead = false, songId = "s7"))

        assertTrue(socket.sent.isEmpty())
        assertEquals("s7", client.state.value.session?.songId)
    }

    @Test
    fun `el seguidor no manda GOTO`() = runTest {
        val client = client()
        client.connect()
        opened()
        serverSays(state(live = true, youLead = false, songId = "s1"))

        client.goTo("s2")
        client.end()

        assertTrue(socket.sent.isEmpty())
    }

    @Test
    fun `el líder manda GOTO y END`() = runTest {
        val client = client()
        client.connect()
        opened()
        serverSays(state(live = true, youLead = true, songId = "s1"))

        client.goTo("s2")
        client.end()

        assertEquals(
            listOf("""{"type":"GOTO","songId":"s2"}""", """{"type":"END"}"""),
            socket.sent
        )
    }

    @Test
    fun `si se corta, reintenta con espera creciente y el líder recupera el mando`() = runTest {
        val client = client()
        client.connect()
        opened()
        serverSays(state(live = true, youLead = true, songId = "s3"))

        socket.listener.onFailure(null)
        runCurrent()
        assertEquals(LiveConnection.RECONNECTING, client.state.value.connection)

        advanceTimeBy(999)
        assertEquals(1, socket.opens)
        advanceTimeBy(2)
        assertEquals(2, socket.opens)

        opened()
        assertEquals("""{"type":"START","songId":"s3"}""", socket.sent.last())
    }

    @Test
    fun `sin sesión no reintenta y explica por qué`() = runTest {
        val client = client()
        client.connect()

        socket.listener.onFailure(401)
        runCurrent()
        advanceTimeBy(60_000)

        assertEquals(1, socket.opens)
        assertEquals(LiveConnection.OFF, client.state.value.connection)
        assertNotNull(client.state.value.error)
    }

    @Test
    fun `cerrar a mano no reconecta aunque llegue el aviso de cierre`() = runTest {
        val client = client()
        client.connect()
        opened()

        client.close()
        socket.listener.onClosed()
        runCurrent()
        advanceTimeBy(60_000)

        assertEquals(1, socket.opens)
        assertEquals(1, socket.closedByApp)
        assertEquals(LiveConnection.OFF, client.state.value.connection)
    }

    @Test
    fun `un error del servidor se enseña`() = runTest {
        val client = client()
        client.connect()
        opened()

        serverSays("""{"type":"ERROR","message":"Ana ya está dirigiendo"}""")

        assertEquals("Ana ya está dirigiendo", client.state.value.error)
    }

    @Test
    fun `la espera entre reintentos crece hasta 30 segundos`() {
        assertEquals(1_000L, LiveClient.backoffMillis(0))
        assertEquals(2_000L, LiveClient.backoffMillis(1))
        assertEquals(16_000L, LiveClient.backoffMillis(4))
        assertEquals(30_000L, LiveClient.backoffMillis(5))
        assertEquals(30_000L, LiveClient.backoffMillis(40))
        assertNull(LiveClient.fatalMessage(500))
    }
}
