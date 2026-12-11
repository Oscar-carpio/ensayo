package dev.oscarsoria.ensayo.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import dev.oscarsoria.ensayo.domain.util.EventDates
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class InicioViewModel @Inject constructor(
    setlistRepository: SetlistRepository,
    songRepository: SongRepository,
    sharing: SharingRepository,
    preferences: PreferencesRepository
) : ViewModel() {

    // combine con tipos llega hasta 5 flujos. Para no pasarnos, primero juntamos
    // en una sola lista todo lo de los setlists favoritos
    private val quickSetlists = combine(
        setlistRepository.observeSetlists(),
        sharing.observeShared(),
        preferences.favoriteSetlistIds
    ) { own, shared, ids -> QuickSetlists.build(own, shared, ids) }

    val uiState: StateFlow<InicioUiState> = combine(
        setlistRepository.observeUpcoming(from = EventDates.todayMillis()),
        songRepository.observeSongs(),
        preferences.favoriteSongIds,
        quickSetlists
    ) { events, songs, favoriteIds, quick ->
        InicioUiState(
            isLoading = false,
            greeting = EventDates.greeting(LocalTime.now().hour),
            nextEvent = events.firstOrNull(),
            laterEvents = events.drop(1).take(MAX_LATER_EVENTS),
            favorites = songs.filter { it.id in favoriteIds },
            quickSetlists = quick,
            songCount = songs.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InicioUiState()
    )

    companion object {
        const val MAX_LATER_EVENTS = 3
    }
}
