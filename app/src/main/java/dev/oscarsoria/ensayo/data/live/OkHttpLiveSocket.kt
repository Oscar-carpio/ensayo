package dev.oscarsoria.ensayo.data.live

import dev.oscarsoria.ensayo.BuildConfig
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

// WebSocket con OkHttp. Usa el MISMO OkHttpClient que Retrofit, así que el AuthInterceptor
// añade "Authorization: Bearer ..." también al handshake. No hace falta nada más para el login.
@Singleton
class OkHttpLiveSocket(baseClient: OkHttpClient, private val baseUrl: String) : LiveSocket {

    @Inject
    constructor(baseClient: OkHttpClient) : this(baseClient, BuildConfig.API_BASE_URL)

    // Un "ping" cada 20 s: mantiene viva la conexión aunque nadie cambie de canción
    // y detecta antes si el móvil se ha quedado sin red
    private val client = baseClient.newBuilder()
        .pingInterval(PING_SECONDS, TimeUnit.SECONDS)
        .build()

    override fun open(setlistId: String, listener: LiveSocket.Listener): LiveSocket.Handle {
        // OkHttp acepta http(s):// y lo cambia él solo a ws(s)://
        val request = Request.Builder()
            .url("${baseUrl}ws/live?setlistId=$setlistId")
            .build()
        val socket = client.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) = listener.onOpen()

                override fun onMessage(webSocket: WebSocket, text: String) =
                    listener.onMessage(text)

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket.close(NORMAL_CLOSURE, null)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) =
                    listener.onClosed()

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) =
                    listener.onFailure(response?.code)
            }
        )
        return object : LiveSocket.Handle {
            override fun send(text: String): Boolean = socket.send(text)

            override fun close() {
                // close() manda antes lo que quedara en la cola (por ejemplo, un END)
                socket.close(NORMAL_CLOSURE, null)
            }
        }
    }

    private companion object {
        const val PING_SECONDS = 20L
        const val NORMAL_CLOSURE = 1000
    }
}
