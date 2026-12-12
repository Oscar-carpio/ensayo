package dev.oscarsoria.ensayo.data.live

import dev.oscarsoria.ensayo.domain.live.ActiveLive
import dev.oscarsoria.ensayo.domain.live.LiveMusician
import dev.oscarsoria.ensayo.domain.live.LiveSession
import dev.oscarsoria.ensayo.domain.model.Avatar
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

// Los mensajes del directo viajan como texto JSON por el WebSocket.
// Todos llevan "type": STATE y ERROR los manda el servidor; START, GOTO y END, la app.

@Serializable
data class LiveMusicianDto(val id: String, val name: String, val avatar: String? = null)

// Un solo DTO para todo lo que llega: según "type" se usan unos campos u otros
@Serializable
data class LiveEventDto(
    val type: String,
    val live: Boolean = false,
    val leaderName: String? = null,
    val leaderOnline: Boolean = false,
    val songId: String? = null,
    val musicians: List<LiveMusicianDto> = emptyList(),
    val youLead: Boolean = false,
    val canLead: Boolean = false,
    val message: String? = null
)

@Serializable
data class LiveCommandDto(val type: String, val songId: String? = null)

// GET /api/live
@Serializable
data class LiveSessionDto(
    val setlistId: String,
    val setlistName: String,
    val yours: Boolean = false,
    val leader: LiveMusicianDto,
    val leaderOnline: Boolean = true,
    val songId: String? = null,
    val musicians: Int = 0,
    val youLead: Boolean = false
)

// Lo que llega, ya traducido
sealed interface LiveIncoming {
    data class State(val session: LiveSession) : LiveIncoming

    data class Error(val message: String) : LiveIncoming
}

class LiveProtocol(
    // ignoreUnknownKeys: si el servidor añade campos nuevos, la app vieja no se rompe
    private val json: Json = Json { ignoreUnknownKeys = true }
) {

    fun start(songId: String): String = encode(LiveCommandDto(START, songId))

    fun goTo(songId: String): String = encode(LiveCommandDto(GOTO, songId))

    fun end(): String = encode(LiveCommandDto(END))

    // null = mensaje que no entendemos (lo ignoramos en vez de cerrar la app)
    fun decode(text: String): LiveIncoming? {
        val dto = try {
            json.decodeFromString<LiveEventDto>(text)
        } catch (e: SerializationException) {
            return null
        } catch (e: IllegalArgumentException) {
            return null
        }
        return when (dto.type) {
            STATE -> LiveIncoming.State(dto.toSession())
            ERROR -> LiveIncoming.Error(dto.message ?: "Error en el directo")
            else -> null
        }
    }

    private fun encode(command: LiveCommandDto): String = json.encodeToString(command)

    companion object {
        const val START = "START"
        const val GOTO = "GOTO"
        const val END = "END"
        const val STATE = "STATE"
        const val ERROR = "ERROR"
    }
}

fun LiveEventDto.toSession() = LiveSession(
    live = live,
    leaderName = leaderName,
    leaderOnline = leaderOnline,
    songId = songId,
    musicians = musicians.map { LiveMusician(it.id, it.name, Avatar.fromKey(it.avatar)) },
    youLead = youLead,
    canLead = canLead
)

fun LiveSessionDto.toDomain() = ActiveLive(
    setlistId = setlistId,
    setlistName = setlistName,
    yours = yours,
    leaderName = leader.name,
    leaderAvatar = Avatar.fromKey(leader.avatar),
    leaderOnline = leaderOnline,
    songId = songId,
    musicians = musicians,
    youLead = youLead
)
