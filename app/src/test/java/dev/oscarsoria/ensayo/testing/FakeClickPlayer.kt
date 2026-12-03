package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.metronome.ClickPlayer

// Apunta los clics en vez de sonar: así el test puede contarlos
class FakeClickPlayer : ClickPlayer {
    val clicks = mutableListOf<Boolean>()
    var released = false

    override fun click(accent: Boolean) {
        clicks += accent
    }

    override fun release() {
        released = true
    }
}
