package dev.oscarsoria.ensayo.data.live

// Lo mínimo que necesita LiveClient de un WebSocket. En la app lo hace OkHttp
// (OkHttpLiveSocket); en los tests, un socket de mentira que controlamos a mano.
interface LiveSocket {

    fun open(setlistId: String, listener: Listener): Handle

    interface Handle {
        // false = no se pudo poner en la cola (la conexión ya estaba cerrada)
        fun send(text: String): Boolean

        fun close()
    }

    // OJO: OkHttp llama a estos métodos desde SUS hilos, no desde el principal
    interface Listener {
        fun onOpen()

        fun onMessage(text: String)

        fun onClosed()

        // httpCode: si el servidor rechazó la conexión (401 sin sesión, 404 sin acceso...)
        fun onFailure(httpCode: Int?)
    }
}
