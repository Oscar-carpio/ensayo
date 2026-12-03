package dev.oscarsoria.ensayo.ui.directo

import dev.oscarsoria.ensayo.domain.metronome.ClickPlayer
import dev.oscarsoria.ensayo.domain.metronome.Tempo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Cuenta "1, 2, 3, 4" y después sigue marcando el pulso hasta que lo pares.
 * No sabe nada de Android: recibe el scope (viewModelScope) y el ClickPlayer desde fuera.
 */
class Metronome(private val scope: CoroutineScope, private val clickPlayer: ClickPlayer) {
    // 1..4 mientras cuenta; null cuando no está contando
    private val _countIn = MutableStateFlow<Int?>(null)
    val countIn: StateFlow<Int?> = _countIn.asStateFlow()

    // Tiempo del compás (1..4) mientras suena; null si está parado
    private val _beat = MutableStateFlow<Int?>(null)
    val beat: StateFlow<Int?> = _beat.asStateFlow()

    private val _soundEnabled = MutableStateFlow(false)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private var job: Job? = null

    val isCountingIn: Boolean
        get() = _countIn.value != null

    fun toggleSound() {
        _soundEnabled.update { !it }
    }

    fun start(bpm: Int, withCountIn: Boolean, onCountInFinished: () -> Unit) {
        stop()
        val interval = Tempo.beatIntervalMillis(bpm)
        job = scope.launch {
            if (withCountIn) {
                for (number in 1..Tempo.BEATS_PER_BAR) {
                    _countIn.value = number
                    click(accent = number == 1)
                    delay(interval)
                }
                _countIn.value = null
            }
            onCountInFinished()
            var count = 0
            // Bucle infinito: termina cuando stop() cancela el job
            while (true) {
                val beatInBar = count % Tempo.BEATS_PER_BAR + 1
                _beat.value = beatInBar
                click(accent = beatInBar == 1)
                count++
                delay(interval)
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        _countIn.value = null
        _beat.value = null
    }

    private fun click(accent: Boolean) {
        if (_soundEnabled.value) clickPlayer.click(accent)
    }
}
