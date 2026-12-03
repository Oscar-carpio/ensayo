package dev.oscarsoria.ensayo.data.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import dev.oscarsoria.ensayo.domain.tuner.PitchTracker
import dev.oscarsoria.ensayo.domain.tuner.YinPitchDetector
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive

class MicrophonePitchTracker @Inject constructor() : PitchTracker {

    // La pantalla pide el permiso RECORD_AUDIO antes de llamar a esto
    @SuppressLint("MissingPermission")
    override fun pitches(): Flow<Float?> = flow {
        val minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL, ENCODING)
        val record = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            SAMPLE_RATE,
            CHANNEL,
            ENCODING,
            maxOf(minBuffer, CHUNK_SIZE * BYTES_PER_SAMPLE * 2)
        )
        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            error("No se pudo abrir el micrófono")
        }
        val detector = YinPitchDetector(SAMPLE_RATE)
        val raw = ShortArray(CHUNK_SIZE)
        val samples = FloatArray(CHUNK_SIZE)
        try {
            record.startRecording()
            while (currentCoroutineContext().isActive) {
                // read() se queda esperando hasta tener el trozo entero
                val read = record.read(raw, 0, CHUNK_SIZE)
                if (read < CHUNK_SIZE) continue
                // De números enteros (-32768..32767) a decimales (-1..1), lo que espera YIN
                for (i in 0 until CHUNK_SIZE) samples[i] = raw[i] / 32_768f
                emit(detector.detect(samples))
            }
        } finally {
            // Al salir de la pantalla (o ir a segundo plano) se apaga el micrófono
            record.stop()
            record.release()
        }
    }.flowOn(Dispatchers.Default) // leer y calcular, siempre fuera del hilo principal

    private companion object {
        const val SAMPLE_RATE = 44_100
        const val CHANNEL = AudioFormat.CHANNEL_IN_MONO
        const val ENCODING = AudioFormat.ENCODING_PCM_16BIT
        const val BYTES_PER_SAMPLE = 2

        // 4 096 muestras ≈ 93 ms: unas 10 lecturas por segundo
        const val CHUNK_SIZE = 4_096
    }
}
