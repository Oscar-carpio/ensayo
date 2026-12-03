package dev.oscarsoria.ensayo.ui.acordes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.oscarsoria.ensayo.domain.chordpro.ChordNotation
import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.chords.ChordShape
import dev.oscarsoria.ensayo.domain.chords.PianoChords

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChordDetailSheet(
    shape: ChordShape,
    notation: Notation,
    onDismiss: () -> Unit,
    instrument: ChordInstrument = ChordInstrument.GUITAR
) {
    // Solo en piano; null en guitarra (o si no sabemos calcularlo)
    val pianoKeys = PianoChords.keysFor(shape.name)
        .takeIf { instrument == ChordInstrument.PIANO }
    // En piano, las notas de grave a agudo; en guitarra, las que suenan
    val noteNames = if (pianoKeys != null) PianoChords.noteNames(pianoKeys) else shape.notes()
    val notes = noteNames.joinToString(" · ") { ChordNotation.convertChord(it, notation) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                ChordNotation.convertChord(shape.name, notation),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            if (pianoKeys != null) {
                PianoKeyboard(
                    pianoKeys,
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                )
            } else {
                ChordDiagram(
                    shape,
                    Modifier
                        .width(220.dp)
                        .padding(vertical = 16.dp)
                )
            }
            Text("Notas: $notes", style = MaterialTheme.typography.bodyLarge)
            Text(
                if (pianoKeys != null) {
                    "Posición fundamental: la nota más grave es la que da nombre al acorde."
                } else {
                    "Los números son los dedos: 1 índice, 2 corazón, 3 anular, 4 meñique."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
