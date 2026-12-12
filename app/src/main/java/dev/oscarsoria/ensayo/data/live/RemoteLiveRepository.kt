package dev.oscarsoria.ensayo.data.live

import dev.oscarsoria.ensayo.data.remote.EnsayoApi
import dev.oscarsoria.ensayo.data.remote.apiCall
import dev.oscarsoria.ensayo.domain.live.ActiveLive
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.LiveRepository
import dev.oscarsoria.ensayo.domain.repository.LiveSessionClient
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope

class RemoteLiveRepository @Inject constructor(
    private val api: EnsayoApi,
    private val socket: OkHttpLiveSocket
) : LiveRepository {

    override suspend fun activeSessions(): ApiResult<List<ActiveLive>> =
        apiCall { api.liveSessions().map { it.toDomain() } }

    override fun openSession(setlistId: String, scope: CoroutineScope): LiveSessionClient =
        LiveClient(setlistId, socket, scope)
}
