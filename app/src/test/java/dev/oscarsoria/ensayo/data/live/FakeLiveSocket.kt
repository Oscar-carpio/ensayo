package dev.oscarsoria.ensayo.data.live

// Un WebSocket de mentira: apunta lo que se manda y nos deja simular lo que llega
class FakeLiveSocket : LiveSocket {

    var opens = 0
    val sent = mutableListOf<String>()
    var closedByApp = 0
    lateinit var listener: LiveSocket.Listener

    override fun open(setlistId: String, listener: LiveSocket.Listener): LiveSocket.Handle {
        opens++
        this.listener = listener
        return object : LiveSocket.Handle {
            override fun send(text: String): Boolean {
                sent += text
                return true
            }

            override fun close() {
                closedByApp++
            }
        }
    }
}
