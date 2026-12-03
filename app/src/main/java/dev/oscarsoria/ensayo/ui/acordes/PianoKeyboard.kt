package dev.oscarsoria.ensayo.ui.acordes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.oscarsoria.ensayo.domain.chords.PianoChords
import dev.oscarsoria.ensayo.ui.theme.AmberSecondaryDark
import dev.oscarsoria.ensayo.ui.theme.IndigoPrimaryLight

// Un teclado de dos octavas con las teclas del acorde pintadas
@Composable
fun PianoKeyboard(keys: List<Int>, modifier: Modifier = Modifier) {
    // El teclado es blanco y negro también en modo oscuro (como uno de verdad),
    // así que las teclas pulsadas usan colores fijos de la paleta que se ven en los dos
    val outline = MaterialTheme.colorScheme.outline
    val pressed = IndigoPrimaryLight
    val pressedBlack = AmberSecondaryDark
    val pressedSet = keys.toSet()

    val allKeys = PianoChords.FIRST_KEY until PianoChords.FIRST_KEY + PianoChords.KEY_COUNT
    val whiteKeys = allKeys.filterNot { PianoChords.isBlack(it) }

    Canvas(modifier.aspectRatio(whiteKeys.size / 5f)) {
        val whiteWidth = size.width / whiteKeys.size
        val blackWidth = whiteWidth * 0.6f
        val blackHeight = size.height * 0.62f
        val corner = CornerRadius(3.dp.toPx())
        val line = 1.dp.toPx()

        // 1. Teclas blancas, una al lado de otra
        whiteKeys.forEachIndexed { index, key ->
            val topLeft = Offset(index * whiteWidth, 0f)
            val keySize = Size(whiteWidth, size.height)
            drawRoundRect(
                color = if (key in pressedSet) pressed else Color.White,
                topLeft = topLeft,
                size = keySize,
                cornerRadius = corner
            )
            drawRoundRect(outline, topLeft, keySize, corner, style = Stroke(line))
        }

        // 2. Teclas negras, encima, entre dos blancas. Van detrás de C, D, F, G y A
        whiteKeys.forEachIndexed { index, white ->
            val black = white + 1
            if (black in allKeys && PianoChords.isBlack(black)) {
                val x = (index + 1) * whiteWidth - blackWidth / 2
                drawRoundRect(
                    color = if (black in pressedSet) pressedBlack else Color(0xFF1B1B21),
                    topLeft = Offset(x, 0f),
                    size = Size(blackWidth, blackHeight),
                    cornerRadius = corner
                )
            }
        }
    }
}
