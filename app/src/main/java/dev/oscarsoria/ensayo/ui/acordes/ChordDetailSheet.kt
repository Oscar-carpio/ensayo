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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChordDetailSheet(shape: ChordShape, notation: Notation, onDismiss: () -> Unit) {
    val notes = shape.notes().joinToString(" · ") { ChordNotation.convertChord(it, notation) }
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
            ChordDiagram(
                shape,
                Modifier
                    .width(220.dp)
                    .padding(vertical = 16.dp)
            )
            Text("Notas: $notes", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Los números son los dedos: 1 índice, 2 corazón, 3 anular, 4 meñique.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
