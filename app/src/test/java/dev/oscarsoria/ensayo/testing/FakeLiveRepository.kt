package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.live.ActiveLive
import dev.oscarsoria.ensayo.domain.live.LiveClientState
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.LiveRepository
import dev.oscarsoria.ensayo.domain.repository.LiveSessionClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow

class FakeLiveRepository : LiveRepository {

    var sessions: ApiResult<List<ActiveLive>> = ApiResult.Success(emptyList())
    var calls = 0

    override suspend fun activeSessions(): ApiResult<List<ActiveLive>> {
        calls++
        return sessions
    }

    override fun openSession(setlistId: String, scope: CoroutineScope): LiveSessionClient =
        FakeLiveSessionClient()
}

class FakeLiveSessionClient : LiveSessionClient {
    override val state = MutableStateFlow(LiveClientState())
    val sent = mutableListOf<String>()

    override fun connect(autoLeadSongId: String?) {
        sent += "connect:$autoLeadSongId"
    }

    override fun goTo(songId: String) {
        sent += "goTo:$songId"
    }

    override fun end() {
        sent += "end"
    }

    override fun close() {
        sent += "close"
    }
}
