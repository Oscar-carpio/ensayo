package dev.oscarsoria.ensayo.data.audio

import android.media.AudioManager
import android.media.ToneGenerator
import dev.oscarsoria.ensayo.domain.metronome.ClickPlayer
import javax.inject.Inject

// Usa los pitidos que trae Android: no hace falta ningún archivo de sonido
class ToneClickPlayer @Inject constructor() : ClickPlayer {

    // Se crea la primera vez que suena. runCatching: en algún móvil raro puede fallar
    private var generator: ToneGenerator? = null

    override fun click(accent: Boolean) {
        val tone = generator
            ?: runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, VOLUME) }
                .getOrNull()
                ?.also { generator = it }
            ?: return
        // El primer tiempo suena más agudo para saber dónde empieza el compás
        val type = if (accent) ToneGenerator.TONE_DTMF_D else ToneGenerator.TONE_DTMF_1
        tone.startTone(type, CLICK_MILLIS)
    }

    override fun release() {
        generator?.release()
        generator = null
    }

    private companion object {
        const val VOLUME = 80
        const val CLICK_MILLIS = 40
    }
}
