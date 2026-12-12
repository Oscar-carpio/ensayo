package dev.oscarsoria.ensayo.ui.directo

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.chordpro.renderChordPro
import dev.oscarsoria.ensayo.domain.chordpro.renderKey
import dev.oscarsoria.ensayo.domain.live.LiveClientState
import dev.oscarsoria.ensayo.domain.metronome.ClickPlayer
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.repository.LiveRepository
import dev.oscarsoria.ensayo.domain.repository.LiveSessionClient
import dev.oscarsoria.ensayo.domain.repository.PreferencesRepository
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
import dev.oscarsoria.ensayo.domain.repository.SharingRepository
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import dev.oscarsoria.ensayo.domain.repository.SyncRepository
import dev.oscarsoria.ensayo.ui.navigation.DirectoRoute
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class DirectoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val songRepository: SongRepository,
    private val setlistRepository: SetlistRepository,
    private val sharing: SharingRepository,
    preferences: PreferencesRepository,
    private val clickPlayer: ClickPlayer,
    private val liveRepository: LiveRepository,
    private val syncRepository: SyncRepository
) : ViewModel() {
    private val route = savedStateHandle.toRoute<DirectoRoute>()

    // La cola: todo el setlist, o una lista de una sola canción. null = todavía cargando
    private val queue: StateFlow<List<SetlistItem>?> = queueFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val currentSongId = MutableStateFlow(route.id)

    val uiState: StateFlow<DirectoUiState> = combine(
        queue,
        currentSongId,
        preferences.notation,
        preferences.fontSize
    ) { items, currentId, notation, fontSize ->
        val index = items?.indexOfFirst { it.song.id == currentId } ?: -1
        when {
            items == null -> DirectoUiState.Loading
            index < 0 -> DirectoUiState.NotFound
            else -> {
                val item = items[index]
                DirectoUiState.Success(
                    songId = item.song.id,
                    title = item.song.title,
                    displayKey = renderKey(item.song.musicalKey, item.semitones, notation),
                    lines = renderChordPro(item.song.content, item.semitones, notation),
                    fontSize = fontSize + LIVE_EXTRA_SIZE,
                    position = index + 1,
                    total = items.size,
                    nextTitle = items.getOrNull(index + 1)?.song?.title,
                    bpm = item.song.bpm
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DirectoUiState.Loading
    )

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _speed = MutableStateFlow(DEFAULT_SPEED)
    val speed: StateFlow<Int> = _speed.asStateFlow()

    // El metrónomo va antes que beat: en Kotlin las propiedades se crean en orden
    private val metronome = Metronome(viewModelScope, clickPlayer)
    val beat: StateFlow<Int?> = metronome.beat
    val soundEnabled: StateFlow<Boolean> = metronome.soundEnabled

    // Apagado al entrar: el músico lo enciende a mano si lo quiere
    private val _metronomeOn = MutableStateFlow(false)
    val metronomeOn: StateFlow<Boolean> = _metronomeOn.asStateFlow()

    // Play/Pausa solo mueve la letra. Sin cuenta atrás: arranca al momento
    fun togglePlay() {
        _isPlaying.update { !it }
    }

    fun pause() {
        _isPlaying.value = false
    }

    // Enciende o apaga el metrónomo. Va aparte del autoscroll
    fun toggleMetronome() {
        if (_metronomeOn.value) {
            stopMetronome()
        } else {
            startMetronome()
        }
    }

    fun toggleSound() {
        metronome.toggleSound()
    }

    fun faster() {
        _speed.update { (it + 1).coerceAtMost(MAX_SPEED) }
    }

    fun slower() {
        _speed.update { (it - 1).coerceAtLeast(MIN_SPEED) }
    }

    fun next() = goTo(step = 1)

    fun previous() = goTo(step = -1)

    private fun goTo(step: Int) {
        val target = queue.value?.songIdAt(currentSongId.value, step) ?: return
        val session = liveState.value.session
        when {
            // Soy el líder: los demás vienen conmigo
            session?.youLead == true -> live?.goTo(target)
            // Sigo a alguien y me muevo por mi cuenta: dejo de seguirle (botón "Seguir" para volver)
            session?.live == true -> following.value = false
        }
        showSong(target)
    }

    private fun showSong(target: String) {
        if (target == currentSongId.value) return
        // Cada canción empieza parada: el músico decide cuándo arrancar
        pause()
        val wasOn = _metronomeOn.value
        stopMetronome()
        currentSongId.value = target
        // Si el metrónomo estaba encendido, sigue con el tempo de la canción nueva
        if (wasOn) startMetronome()
    }

    private fun startMetronome() {
        val bpm = currentBpm() ?: return
        metronome.start(bpm, withCountIn = false) {}
        _metronomeOn.value = true
    }

    private fun stopMetronome() {
        metronome.stop()
        _metronomeOn.value = false
    }

    // ---------- En vivo: seguir al líder o dirigir ----------

    // La conexión con el directo de los demás. null = nunca se ha pulsado "En vivo"
    private var live: LiveSessionClient? = null
    private val liveState = MutableStateFlow(LiveClientState())

    // false = el músico se ha ido a mirar otra canción por su cuenta
    private val following = MutableStateFlow(true)

    // La barra "en vivo" solo tiene sentido en el directo de un setlist
    val liveUi: StateFlow<LiveUi?> = combine(liveState, following, queue) { state, follow, items ->
        if (route.setlistId == null) null else LiveFollow.ui(state, follow, items)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Para no pedir lo compartido una y otra vez
    private var refreshedForLive = false

    init {
        // Seguir al líder: cada vez que cambia su canción (o llega la cola), saltamos a ella
        viewModelScope.launch {
            combine(liveState, following, queue) { state, follow, items ->
                LiveFollow.target(state.session, follow, items)
            }.distinctUntilChanged().filterNotNull().collect { showSong(it) }
        }
        // Si el líder va por una canción que no tenemos, pedimos lo compartido otra vez (una vez)
        viewModelScope.launch {
            combine(liveState, following, queue) { state, follow, items ->
                LiveFollow.isMissing(state.session, follow, items)
            }.distinctUntilChanged().collect { missing ->
                if (missing && route.shared && !refreshedForLive) {
                    refreshedForLive = true
                    sharing.refreshShared()
                }
            }
        }
        // Venimos del aviso "Unirse" de Inicio: nos conectamos ya, para seguir
        if (route.live) startLive(lead = false)
    }

    fun onLiveAction(action: LiveAction) {
        when (action) {
            LiveAction.START, LiveAction.LEAD -> startLive(lead = true)
            LiveAction.FOLLOW -> following.value = true
            LiveAction.END -> {
                live?.end()
                live?.close()
            }
            LiveAction.LEAVE -> live?.close()
        }
    }

    // lead = true: "si nadie dirige, dirijo yo". Si ya dirige otro, simplemente le sigo
    private fun startLive(lead: Boolean) {
        val setlistId = route.setlistId ?: return
        val client = live ?: liveRepository.openSession(setlistId, viewModelScope).also { client ->
            live = client
            viewModelScope.launch { client.state.collect { liveState.value = it } }
        }
        following.value = true
        viewModelScope.launch {
            // Antes de dirigir subimos los cambios: los demás necesitan las mismas canciones.
            // Si falla (sin internet) da igual: la conexión dirá lo que pase
            if (lead && !route.shared) syncRepository.sync()
            client.connect(autoLeadSongId = if (lead) currentSongId.value else null)
        }
    }

    // Lo leemos de la cola y no de uiState: así vale aunque nadie esté mirando la pantalla
    private fun currentBpm(): Int? =
        queue.value?.firstOrNull { it.song.id == currentSongId.value }?.song?.bpm

    // El ViewModel muere al salir del directo: paramos el metrónomo y soltamos el audio
    override fun onCleared() {
        // Si dirigía, salir del directo lo termina para todos (end no hace nada si no dirijo)
        live?.end()
        live?.close()
        metronome.stop()
        clickPlayer.release()
    }

    private fun queueFlow(): Flow<List<SetlistItem>> {
        val setlistId = route.setlistId
        return if (setlistId != null && route.shared) {
            // Setlist que me compartieron: sus canciones están en las tablas shared_*
            sharing.observeSharedItems(setlistId)
        } else if (setlistId != null) {
            setlistRepository.observeItems(setlistId)
        } else {
            songRepository.observeSong(route.id).map { song ->
                listOfNotNull(
                    song?.let { SetlistItem(song = it, position = 0, semitones = route.semitones) }
                )
            }
        }
    }

    companion object {
        // En el escenario la letra va más grande que en la ficha
        const val LIVE_EXTRA_SIZE = 6
        const val MIN_SPEED = 1
        const val MAX_SPEED = 10
        const val DEFAULT_SPEED = 3
    }
}
