package com.example.ensayo.di

import com.example.ensayo.data.audio.ToneClickPlayer
import com.example.ensayo.domain.metronome.ClickPlayer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AudioModule {

    // Sin @Singleton: cada pantalla de directo tiene su propio reproductor y lo libera al salir
    @Binds
    abstract fun bindClickPlayer(impl: ToneClickPlayer): ClickPlayer
}
