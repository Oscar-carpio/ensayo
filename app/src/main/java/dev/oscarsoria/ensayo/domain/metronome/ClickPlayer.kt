package dev.oscarsoria.ensayo.domain.metronome

// Lo que suena en cada pulso. Es una interfaz para poder cambiarla por un fake en los tests
interface ClickPlayer {
    // accent = true en el primer tiempo del compás (suena distinto)
    fun click(accent: Boolean)

    fun release()
}
