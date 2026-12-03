package dev.oscarsoria.ensayo.ui.afinador

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Medio círculo de -50 a +50 cents con una aguja. cents = null -> aguja escondida
@Composable
fun TunerGauge(
    cents: Float?,
    trackColor: Color,
    inTuneColor: Color,
    needleColor: Color,
    modifier: Modifier = Modifier
) {
    // La aguja se mueve suave en vez de saltar de una lectura a otra
    val animated by animateFloatAsState(
        targetValue = (cents ?: 0f).coerceIn(-MAX_CENTS, MAX_CENTS),
        label = "aguja"
    )

    Canvas(modifier.aspectRatio(2f)) {
        val stroke = 10.dp.toPx()
        val radius = size.width / 2 - stroke
        val center = Offset(size.width / 2, size.height - stroke / 2)
        val arcTopLeft = Offset(center.x - radius, center.y - radius)
        val arcSize = Size(radius * 2, radius * 2)

        // En Canvas, 180° es la izquierda y 270° arriba del todo
        fun angleFor(c: Float) = 270f + c / MAX_CENTS * 90f

        // 1. Arco de fondo
        drawArc(
            color = trackColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        // 2. Zona verde: ±5 cents
        drawArc(
            color = inTuneColor,
            startAngle = angleFor(-IN_TUNE),
            sweepAngle = angleFor(IN_TUNE) - angleFor(-IN_TUNE),
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(stroke)
        )
        // 3. Marcas cada 10 cents
        for (mark in -50..50 step 10) {
            val rad = angleFor(mark.toFloat()) * PI.toFloat() / 180f
            val outer = radius - stroke
            val inner = outer - if (mark == 0) 18.dp.toPx() else 10.dp.toPx()
            drawLine(
                trackColor,
                Offset(center.x + inner * cos(rad), center.y + inner * sin(rad)),
                Offset(center.x + outer * cos(rad), center.y + outer * sin(rad)),
                strokeWidth = 2.dp.toPx()
            )
        }
        // 4. La aguja
        if (cents != null) {
            val rad = angleFor(animated) * PI.toFloat() / 180f
            val length = radius - stroke * 1.5f
            drawLine(
                needleColor,
                center,
                Offset(center.x + length * cos(rad), center.y + length * sin(rad)),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(needleColor, radius = 8.dp.toPx(), center = center)
        }
    }
}

private const val MAX_CENTS = 50f
private const val IN_TUNE = 5f
