package dev.oscarsoria.ensayo.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.live.ActiveLive
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.LiveRepository
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import dev.oscarsoria.ensayo.domain.util.EventDates
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class InicioViewModel @Inject constructor(
    setlistRepository: SetlistRepository,
    songRepository: SongRepository,
    private val sharing: SharingRepository,
    preferences: PreferencesRepository,
    private val live: LiveRepository
) : ViewModel() {

    // Directos de otros músicos a los que me puedo unir. Se pregunta al servidor cada 30 s,
    // solo mientras Inicio está en pantalla (WhileSubscribed). Sin sesión o sin red: lista vacía
    val liveSessions: StateFlow<List<ActiveLive>> = flow {
        while (true) {
            val result = live.activeSessions()
            if (result is ApiResult.Success) emit(result.value.filterNot { it.youLead })
            delay(LIVE_POLL_MILLIS)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    // combine con tipos llega hasta 5 flujos. Para no pasarnos, primero juntamos
    // en una sola lista todo lo de los setlists favoritos
    private val quickSetlists = combine(
        setlistRepository.observeSetlists(),
        sharing.observeShared(),
        preferences.favoriteSetlistIds
    ) { own, shared, ids -> QuickSetlists.build(own, shared, ids) }

    // 5 flujos: justo el máximo de combine con tipos
    val uiState: StateFlow<InicioUiState> = combine(
        setlistRepository.observeUpcoming(from = EventDates.todayMillis()),
        songRepository.observeSongs(),
        preferences.favoriteSongIds,
        quickSetlists,
        sharing.observeInvitations()
    ) { events, songs, favoriteIds, quick, invitations ->
        InicioUiState(
            isLoading = false,
            greeting = EventDates.greeting(LocalTime.now().hour),
            nextEvent = events.firstOrNull(),
            laterEvents = events.drop(1).take(MAX_LATER_EVENTS),
            favorites = songs.filter { it.id in favoriteIds },
            quickSetlists = quick,
            songCount = songs.size,
            invitations = invitations
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InicioUiState()
    )

    init {
        // Inicio es lo primero que ves al abrir la app: preguntamos si hay invitaciones.
        // Sin sesión o sin internet no pasa nada: el aviso simplemente no sale.
        viewModelScope.launch { sharing.refreshInvitations() }
    }

    companion object {
        const val MAX_LATER_EVENTS = 3
        const val LIVE_POLL_MILLIS = 30_000L
    }
}
