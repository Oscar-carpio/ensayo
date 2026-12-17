package dev.oscarsoria.ensayo.domain.metronome

object Tempo {
    const val BEATS_PER_BAR = 4
    const val MIN_BPM = 30
    const val MAX_BPM = 300

    // 60 000 ms en un minuto entre los pulsos que caben: 120 BPM -> 500 ms
    fun beatIntervalMillis(bpm: Int): Long = 60_000L / bpm.coerceIn(MIN_BPM, MAX_BPM)
}
