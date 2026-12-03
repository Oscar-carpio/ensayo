package dev.oscarsoria.ensayo.ui.setlist

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.data.share.SetlistTransfer
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import dev.oscarsoria.ensayo.ui.navigation.SetlistDetailRoute
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SetlistDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val setlistRepository: SetlistRepository,
    songRepository: SongRepository,
    private val transfer: SetlistTransfer
) : ViewModel() {
    private val setlistId = savedStateHandle.toRoute<SetlistDetailRoute>().id

    // Eventos de "una sola vez" (abrir el menú de compartir). Un Channel y no un
    // StateFlow, para que al girar la pantalla no se vuelva a abrir.
    private val _shareEvents = Channel<ShareEvent>(Channel.BUFFERED)
    val shareEvents: Flow<ShareEvent> = _shareEvents.receiveAsFlow()

    val uiState: StateFlow<SetlistDetailUiState> = combine(
        setlistRepository.observeSetlist(setlistId),
        setlistRepository.observeItems(setlistId),
        songRepository.observeSongs()
    ) { setlist, items, allSongs ->
        if (setlist == null) {
            SetlistDetailUiState.NotFound
        } else {
            val alreadyIn = items.map { it.song.id }.toSet()
            SetlistDetailUiState.Success(
                setlist = setlist,
                items = items,
                availableSongs = allSongs.filterNot { it.id in alreadyIn }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SetlistDetailUiState.Loading
    )

    // millis = null quita la fecha
    fun setDate(millis: Long?) {
        val current = (uiState.value as? SetlistDetailUiState.Success)?.setlist ?: return
        viewModelScope.launch { setlistRepository.save(current.copy(date = millis)) }
    }

    fun addSong(songId: String) {
        viewModelScope.launch { setlistRepository.addSong(setlistId, songId) }
    }

    fun removeSong(songId: String) {
        viewModelScope.launch { setlistRepository.removeSong(setlistId, songId) }
    }

    fun moveUp(index: Int) {
        viewModelScope.launch { setlistRepository.moveSong(setlistId, index, index - 1) }
    }

    fun moveDown(index: Int) {
        viewModelScope.launch { setlistRepository.moveSong(setlistId, index, index + 1) }
    }

    fun export() {
        viewModelScope.launch {
            val event = try {
                transfer.export(setlistId)?.let { ShareEvent.Ready(it) } ?: ShareEvent.Failed
            } catch (e: IOException) {
                ShareEvent.Failed
            }
            _shareEvents.send(event)
        }
    }
}

sealed interface ShareEvent {
    data class Ready(val uri: Uri) : ShareEvent

    data object Failed : ShareEvent
}
