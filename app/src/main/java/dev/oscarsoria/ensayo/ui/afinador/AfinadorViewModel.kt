package dev.oscarsoria.ensayo.ui.afinador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.oscarsoria.ensayo.domain.tuner.PitchSmoother
import dev.oscarsoria.ensayo.domain.tuner.PitchTracker
import dev.oscarsoria.ensayo.domain.tuner.Tuning
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AfinadorViewModel @Inject constructor(private val tracker: PitchTracker) : ViewModel() {

    private val _uiState = MutableStateFlow(AfinadorUiState())
    val uiState: StateFlow<AfinadorUiState> = _uiState.asStateFlow()

    private val smoother = PitchSmoother()
    private var listening: Job? = null

    // La pantalla lo llama al aparecer (con permiso) y stop() al irse
    fun start() {
        if (listening?.isActive == true) return
        smoother.reset()
        _uiState.update { it.copy(isListening = true, error = null) }
        listening = viewModelScope.launch {
            try {
                tracker.pitches().collect { raw ->
                    val frequency = smoother.add(raw)
                    _uiState.update { state ->
                        state.copy(reading = frequency?.let { state.readingOf(it) })
                    }
                }
            } catch (e: CancellationException) {
                throw e // pararlo es normal, no es un error
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isListening = false, error = "No se pudo usar el micrófono.")
                }
            }
        }
    }

    fun stop() {
        listening?.cancel()
        listening = null
        _uiState.update { it.copy(isListening = false, reading = null) }
    }

    fun onTuningSelected(tuning: Tuning?) {
        smoother.reset()
        _uiState.update { it.copy(tuning = tuning, reading = null) }
    }
}
