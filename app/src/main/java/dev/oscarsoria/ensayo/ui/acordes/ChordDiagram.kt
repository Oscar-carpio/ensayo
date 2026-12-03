package dev.oscarsoria.ensayo.ui.acordes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import dev.oscarsoria.ensayo.domain.chords.ChordShape

@Composable
fun ChordDiagram(shape: ChordShape, modifier: Modifier = Modifier) {
    // Los colores se leen aquí fuera: dentro de Canvas no se puede usar MaterialTheme
    val lineColor = MaterialTheme.colorScheme.onSurface
    val dotColor = MaterialTheme.colorScheme.primary
    val fingerColor = MaterialTheme.colorScheme.onPrimary
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier.aspectRatio(0.85f)) {
        val base = shape.baseFret
        // Márgenes: a la izquierda cabe el "3fr" y arriba las X y O
        val left = size.width * 0.2f
        val right = size.width * 0.92f
        val top = size.height * 0.16f
        val bottom = size.height * 0.95f
        val stringGap = (right - left) / (ChordShape.STRINGS - 1)
        val fretGap = (bottom - top) / ChordShape.VISIBLE_FRETS
        val thin = 1.5.dp.toPx()
        val dotRadius = minOf(stringGap, fretGap) * 0.36f

        fun stringX(string: Int) = left + string * stringGap
        fun fretCenterY(fret: Int) = top + (fret - base + 0.5f) * fretGap

        // 1. Cuerdas (líneas verticales)
        repeat(ChordShape.STRINGS) { string ->
            drawLine(lineColor, Offset(stringX(string), top), Offset(stringX(string), bottom), thin)
        }

        // 2. Trastes (líneas horizontales). Si empezamos en el 1, la primera es la cejuela gorda
        for (fret in 0..ChordShape.VISIBLE_FRETS) {
            val y = top + fret * fretGap
            val width = if (fret == 0 && base == 1) 5.dp.toPx() else thin
            drawLine(lineColor, Offset(left, y), Offset(right, y), width)
        }

        // 3. Si el acorde empieza más abajo del mástil, ponemos "3fr" a la izquierda
        if (base > 1) {
            val label = textMeasurer.measure(
                "${base}fr",
                TextStyle(color = lineColor, fontSize = (fretGap * 0.32f).toSp())
            )
            drawText(label, topLeft = Offset(0f, fretCenterY(base) - label.size.height / 2f))
        }

        // 4. Encima de la cejuela: X = no se toca, O = al aire
        val markY = top - fretGap * 0.5f
        val markRadius = dotRadius * 0.6f
        shape.frets.forEachIndexed { string, fret ->
            val x = stringX(string)
            when (fret) {
                -1 -> {
                    drawLine(
                        lineColor,
                        Offset(x - markRadius, markY - markRadius),
                        Offset(x + markRadius, markY + markRadius),
                        thin
                    )
                    drawLine(
                        lineColor,
                        Offset(x - markRadius, markY + markRadius),
                        Offset(x + markRadius, markY - markRadius),
                        thin
                    )
                }
                0 -> drawCircle(lineColor, markRadius, Offset(x, markY), style = Stroke(thin))
            }
        }

        // 5. Cejilla: una "píldora" que cruza varias cuerdas
        shape.barre?.let { barre ->
            val y = fretCenterY(barre.fret)
            val x1 = stringX(barre.firstString)
            val x2 = stringX(barre.lastString)
            drawRoundRect(
                color = dotColor,
                topLeft = Offset(x1 - dotRadius, y - dotRadius),
                size = Size(x2 - x1 + dotRadius * 2, dotRadius * 2),
                cornerRadius = CornerRadius(dotRadius)
            )
        }

        // 6. Dedos: un círculo con el número dentro
        val fingerStyle = TextStyle(
            color = fingerColor,
            fontSize = (dotRadius * 1.2f).toSp(),
            fontWeight = FontWeight.Bold
        )
        shape.frets.forEachIndexed { string, fret ->
            if (fret > 0) {
                val center = Offset(stringX(string), fretCenterY(fret))
                drawCircle(dotColor, dotRadius, center)
                val finger = shape.fingers[string]
                if (finger > 0) {
                    val text = textMeasurer.measure("$finger", fingerStyle)
                    drawText(
                        text,
                        topLeft = center - Offset(text.size.width / 2f, text.size.height / 2f)
                    )
                }
            }
        }
    }
}
