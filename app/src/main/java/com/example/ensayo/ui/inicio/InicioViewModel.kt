package com.example.ensayo.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ensayo.domain.repository.PreferencesRepository
import com.example.ensayo.domain.repository.SetlistRepository
import com.example.ensayo.domain.repository.SongRepository
import com.example.ensayo.domain.util.EventDates
import dagger.hilt.android.lifecycle.HiltViewModel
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
    preferences: PreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<InicioUiState> = combine(
        setlistRepository.observeUpcoming(from = EventDates.todayMillis()),
        songRepository.observeSongs(),
        preferences.favoriteSongIds
    ) { events, songs, favoriteIds ->
        InicioUiState(
            isLoading = false,
            greeting = EventDates.greeting(LocalTime.now().hour),
            nextEvent = events.firstOrNull(),
            laterEvents = events.drop(1).take(MAX_LATER_EVENTS),
            favorites = songs.filter { it.id in favoriteIds },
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
