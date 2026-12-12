package dev.oscarsoria.ensayo.data.live

import dev.oscarsoria.ensayo.domain.live.LiveClientState
import dev.oscarsoria.ensayo.domain.live.LiveConnection
import dev.oscarsoria.ensayo.domain.repository.LiveSessionClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * La conexión de UN móvil con el directo de UN setlist, con reconexión automática.
 *
 * Regla de oro: todo lo que llega de OkHttp (en sus hilos) lo pasamos al [scope] con launch.
 * Así el estado solo se toca desde un sitio (el hilo principal en la app) y no hay carreras.
 */
class LiveClient(
    private val setlistId: String,
    private val socket: LiveSocket,
    private val scope: CoroutineScope,
    private val protocol: LiveProtocol = LiveProtocol()
) : LiveSessionClient {

    private val _state = MutableStateFlow(LiveClientState())
    override val state: StateFlow<LiveClientState> = _state.asStateFlow()

    private var handle: LiveSocket.Handle? = null
    private var reconnectJob: Job? = null
    private var attempts = 0
    private var closed = true

    // Cada conexión nueva sube el número. Si llega algo de una conexión vieja
    // (por ejemplo, el "cerrado" de la anterior), lo ignoramos
    private var generation = 0

    // "Si nadie dirige, dirijo yo": se usa una vez, con el primer estado que llegue
    private var autoLeadSongId: String? = null

    // Si soy el líder, por qué canción voy. Al reconectar repito START con ella
    private var leadingSongId: String? = null

    override fun connect(autoLeadSongId: String?) {
        this.autoLeadSongId = autoLeadSongId
        if (!closed) {
            // Ya estaba conectado (o conectando): si ahora quiero dirigir, lo intento ya
            _state.value.session?.let { maybeAutoLead() }
            return
        }
        closed = false
        attempts = 0
        open(LiveConnection.CONNECTING)
    }

    override fun goTo(songId: String) {
        if (_state.value.session?.youLead != true) return
        leadingSongId = songId
        handle?.send(protocol.goTo(songId))
    }

    override fun end() {
        if (_state.value.session?.youLead != true) return
        leadingSongId = null
        handle?.send(protocol.end())
    }

    override fun close() {
        closed = true
        reconnectJob?.cancel()
        reconnectJob = null
        handle?.close()
        handle = null
        leadingSongId = null
        autoLeadSongId = null
        _state.value = LiveClientState()
    }

    private fun open(connection: LiveConnection) {
        _state.update { it.copy(connection = connection) }
        generation++
        handle = socket.open(setlistId, Listener(generation))
    }

    private fun onOpen() {
        attempts = 0
        _state.update { it.copy(connection = LiveConnection.CONNECTED, error = null) }
        // ¿Era el líder antes de perder la conexión? Vuelvo a coger el mando
        leadingSongId?.let { handle?.send(protocol.start(it)) }
    }

    private fun onMessage(text: String) {
        when (val incoming = protocol.decode(text)) {
            is LiveIncoming.State -> {
                val session = incoming.session
                _state.update { it.copy(session = session) }
                leadingSongId = if (session.youLead) session.songId else null
                maybeAutoLead()
            }
            is LiveIncoming.Error -> _state.update { it.copy(error = incoming.message) }
            null -> Unit
        }
    }

    private fun maybeAutoLead() {
        val songId = autoLeadSongId ?: return
        val session = _state.value.session ?: return
        autoLeadSongId = null
        if (!session.live && session.canLead) {
            leadingSongId = songId
            handle?.send(protocol.start(songId))
        }
    }

    private fun onDisconnected(httpCode: Int?) {
        handle = null
        val fatal = fatalMessage(httpCode)
        if (fatal != null) {
            // No tiene sentido reintentar: sin sesión o sin acceso seguirá igual
            close()
            _state.value = LiveClientState(error = fatal)
            return
        }
        _state.update { it.copy(connection = LiveConnection.RECONNECTING) }
        val wait = backoffMillis(attempts++)
        reconnectJob = scope.launch {
            delay(wait)
            reconnectJob = null
            if (!closed) open(LiveConnection.RECONNECTING)
        }
    }

    private inner class Listener(private val myGeneration: Int) : LiveSocket.Listener {

        // Salta al scope y, si esta conexión ya no es la actual, no hace nada
        private fun onScope(block: () -> Unit) {
            scope.launch { if (myGeneration == generation && !closed) block() }
        }

        override fun onOpen() = onScope { this@LiveClient.onOpen() }

        override fun onMessage(text: String) = onScope { this@LiveClient.onMessage(text) }

        override fun onClosed() = onScope { onDisconnected(null) }

        override fun onFailure(httpCode: Int?) = onScope { onDisconnected(httpCode) }
    }

    companion object {
        const val MAX_BACKOFF_MS = 30_000L

        // 1 s, 2 s, 4 s, 8 s, 16 s y luego cada 30 s
        fun backoffMillis(attempt: Int): Long =
            (1_000L shl attempt.coerceIn(0, 5)).coerceAtMost(MAX_BACKOFF_MS)

        fun fatalMessage(httpCode: Int?): String? = when (httpCode) {
            401 -> "Inicia sesión en Cuenta para tocar en vivo"
            403, 404 ->
                "Este setlist no está en el servidor o ya no tienes acceso. " +
                    "Sincroniza y vuelve a probar"
            else -> null
        }
    }
}
