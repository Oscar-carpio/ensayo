package dev.oscarsoria.ensayo.ui.acordes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.oscarsoria.ensayo.domain.chords.ChordShape
import dev.oscarsoria.ensayo.domain.chords.PianoChords

// shape = null cuando no tenemos dibujo para ese acorde (por ejemplo, G#dim7)
@Composable
fun ChordCard(
    name: String,
    shape: ChordShape?,
    modifier: Modifier = Modifier,
    instrument: ChordInstrument = ChordInstrument.GUITAR,
    onClick: (() -> Unit)? = null
) {
    val cardShape = RoundedCornerShape(16.dp)
    val colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    )
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = cardShape, colors = colors) {
            ChordCardContent(name, shape, instrument)
        }
    } else {
        Card(modifier = modifier, shape = cardShape, colors = colors) {
            ChordCardContent(name, shape, instrument)
        }
    }
}

@Composable
private fun ChordCardContent(name: String, shape: ChordShape?, instrument: ChordInstrument) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        val pianoKeys = shape?.let { PianoChords.keysFor(it.name) }
        if (instrument == ChordInstrument.PIANO && pianoKeys != null) {
            PianoKeyboard(
                pianoKeys,
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        } else if (instrument == ChordInstrument.GUITAR && shape != null) {
            ChordDiagram(shape, Modifier.fillMaxWidth())
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.85f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Sin diagrama",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
