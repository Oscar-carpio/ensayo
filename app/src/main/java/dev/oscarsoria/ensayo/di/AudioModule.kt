package dev.oscarsoria.ensayo.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.oscarsoria.ensayo.data.audio.MicrophonePitchTracker
import dev.oscarsoria.ensayo.data.audio.ToneClickPlayer
import dev.oscarsoria.ensayo.domain.metronome.ClickPlayer
import dev.oscarsoria.ensayo.domain.tuner.PitchTracker

@Module
@InstallIn(SingletonComponent::class)
abstract class AudioModule {

    // Sin @Singleton: cada pantalla de directo tiene su propio reproductor y lo libera al salir
    @Binds
    abstract fun bindClickPlayer(impl: ToneClickPlayer): ClickPlayer

    @Binds
    abstract fun bindPitchTracker(impl: MicrophonePitchTracker): PitchTracker
}
