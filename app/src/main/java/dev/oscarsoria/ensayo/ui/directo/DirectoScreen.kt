package dev.oscarsoria.ensayo.ui.directo

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.domain.metronome.Tempo
import dev.oscarsoria.ensayo.ui.theme.StageAmber

private val LiveChordColor = StageAmber
private const val DP_PER_SECOND_PER_LEVEL = 12

@Composable
fun DirectoScreen(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DirectoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val speed by viewModel.speed.collectAsStateWithLifecycle()
    val metronomeOn by viewModel.metronomeOn.collectAsStateWithLifecycle()
    val beat by viewModel.beat.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val liveUi by viewModel.liveUi.collectAsStateWithLifecycle()
    LiveModeEffect()
    // El botón Atrás del móvil hace lo mismo que «Salir»
    BackHandler(onBack = onExit)
    DirectoContent(
        uiState = uiState,
        isPlaying = isPlaying,
        speed = speed,
        metronome = MetronomeUi(on = metronomeOn, beat = beat, soundEnabled = soundEnabled),
        onTogglePlay = viewModel::togglePlay,
        onFaster = viewModel::faster,
        onSlower = viewModel::slower,
        onReachedEnd = viewModel::pause,
        onNext = viewModel::next,
        onPrevious = viewModel::previous,
        onToggleMetronome = viewModel::toggleMetronome,
        onToggleSound = viewModel::toggleSound,
        onExit = onExit,
        modifier = modifier,
        liveUi = liveUi,
        onLiveAction = viewModel::onLiveAction
    )
}

// Todo lo del metrónomo junto, para no pasar tres parámetros sueltos
data class MetronomeUi(
    val on: Boolean = false,
    val beat: Int? = null,
    val soundEnabled: Boolean = false
)

@Composable
fun DirectoContent(
    uiState: DirectoUiState,
    isPlaying: Boolean,
    speed: Int,
    metronome: MetronomeUi,
    onTogglePlay: () -> Unit,
    onFaster: () -> Unit,
    onSlower: () -> Unit,
    onReachedEnd: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleMetronome: () -> Unit,
    onToggleSound: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    // null = sin barra "en vivo" (canción suelta, fuera de un setlist)
    liveUi: LiveUi? = null,
    onLiveAction: (LiveAction) -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when (uiState) {
            DirectoUiState.Loading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
            DirectoUiState.NotFound -> Text(
                text = "Canción no encontrada",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
            // key: al cambiar de canción el scroll vuelve arriba
            is DirectoUiState.Success -> key(uiState.songId) {
                LiveSheet(
                    state = uiState,
                    isPlaying = isPlaying,
                    speed = speed,
                    // Con la barra "en vivo" la letra empieza un poco más abajo
                    topPadding = if (liveUi != null) 104.dp else 48.dp,
                    onTogglePlay = onTogglePlay,
                    onReachedEnd = onReachedEnd
                )
            }
        }
        TextButton(
            onClick = onExit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        ) {
            Text("Salir", color = Color.White)
        }
        if (uiState is DirectoUiState.Success && uiState.total > 1) {
            SetlistControls(
                position = uiState.position,
                total = uiState.total,
                onPrevious = onPrevious,
                onNext = onNext,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            )
        }
        liveUi?.let { live ->
            LiveBar(
                live = live,
                onAction = onLiveAction,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(start = 16.dp, end = 16.dp, top = 56.dp)
            )
        }
        if (uiState is DirectoUiState.Success) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Solo si la canción tiene tempo guardado. El número no se enseña
                uiState.bpm?.let { bpm ->
                    MetronomeControls(
                        bpm = bpm,
                        metronome = metronome,
                        onToggleMetronome = onToggleMetronome,
                        onToggleSound = onToggleSound
                    )
                }
                SpeedControls(
                    isPlaying = isPlaying,
                    speed = speed,
                    onTogglePlay = onTogglePlay,
                    onFaster = onFaster,
                    onSlower = onSlower
                )
            }
        }
    }
}

@Composable
private fun LiveSheet(
    state: DirectoUiState.Success,
    isPlaying: Boolean,
    speed: Int,
    topPadding: Dp,
    onTogglePlay: () -> Unit,
    onReachedEnd: () -> Unit
) {
    val listState = rememberLazyListState()
    val pxPerSecond = with(LocalDensity.current) {
        (speed * DP_PER_SECOND_PER_LEVEL).dp.toPx()
    }

    // Autoscroll: en cada fotograma desplaza según el tiempo transcurrido
    LaunchedEffect(isPlaying, pxPerSecond) {
        if (!isPlaying) return@LaunchedEffect
        var lastFrame = withFrameNanos { it }
        while (true) {
            val frame = withFrameNanos { it }
            val seconds = (frame - lastFrame) / 1_000_000_000f
            lastFrame = frame
            listState.scrollBy(pxPerSecond * seconds)
            if (!listState.canScrollForward) {
                onReachedEnd()
                break
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .clickable(interactionSource = null, indication = null, onClick = onTogglePlay),
        contentPadding = PaddingValues(
            start = 24.dp,
            end = 24.dp,
            top = topPadding,
            bottom = 120.dp
        )
    ) {
        item {
            Column {
                Text(
                    text = state.title,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Tono: ${state.displayKey}",
                    color = LiveChordColor,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(24.dp))
            }
        }
        items(state.lines) { line ->
            Column {
                if (line.chords.isNotEmpty()) {
                    Text(
                        text = line.chords,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = state.fontSize.sp,
                        color = LiveChordColor
                    )
                }
                if (line.lyrics.isNotBlank()) {
                    Text(
                        text = line.lyrics,
                        fontFamily = FontFamily.Monospace,
                        fontSize = state.fontSize.sp,
                        color = Color.White
                    )
                } else if (line.chords.isEmpty()) {
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
        state.nextTitle?.let { next ->
            item {
                Text(
                    text = "Siguiente: $next",
                    color = Color.Gray,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 32.dp)
                )
            }
        }
    }
}

@Composable
private fun SpeedControls(
    isPlaying: Boolean,
    speed: Int,
    onTogglePlay: () -> Unit,
    onFaster: () -> Unit,
    onSlower: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(Color.DarkGray.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onSlower) { Text("−", color = Color.White, fontSize = 22.sp) }
        Text("Vel. $speed", color = Color.White)
        TextButton(onClick = onFaster) { Text("+", color = Color.White, fontSize = 22.sp) }
        TextButton(onClick = onTogglePlay) {
            Text(
                text = if (isPlaying) "Pausa" else "▶ Play",
                color = LiveChordColor,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
private fun MetronomeControls(
    bpm: Int,
    metronome: MetronomeUi,
    onToggleMetronome: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(Color.DarkGray.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onToggleMetronome) {
            Text("Metrónomo", color = if (metronome.on) LiveChordColor else Color.Gray)
        }
        // Apagado solo se ve el botón; encendido, el punto que parpadea y el sonido
        if (metronome.on) {
            PulseDot(beat = metronome.beat, intervalMillis = Tempo.beatIntervalMillis(bpm))
            TextButton(onClick = onToggleSound) {
                Text("Sonido", color = if (metronome.soundEnabled) LiveChordColor else Color.Gray)
            }
        }
    }
}

// Se enciende en cada pulso y se va apagando hasta el siguiente. El 1 es ámbar y más grande
@Composable
private fun PulseDot(beat: Int?, intervalMillis: Long) {
    val alpha = remember { Animatable(DIM_ALPHA) }
    LaunchedEffect(beat) {
        if (beat == null) {
            alpha.snapTo(DIM_ALPHA)
        } else {
            alpha.snapTo(1f)
            alpha.animateTo(DIM_ALPHA, tween(durationMillis = (intervalMillis * 0.8f).toInt()))
        }
    }
    val isDownbeat = beat == 1
    Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(if (isDownbeat) 18.dp else 12.dp)
                .graphicsLayer { this.alpha = alpha.value }
                .background(if (isDownbeat) LiveChordColor else Color.White, CircleShape)
        )
    }
}

private const val DIM_ALPHA = 0.25f

@Composable
private fun SetlistControls(
    position: Int,
    total: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(Color.DarkGray.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onPrevious, enabled = position > 1) {
            Text("◀", color = if (position > 1) Color.White else Color.Gray)
        }
        Text("$position / $total", color = Color.White)
        TextButton(onClick = onNext, enabled = position < total) {
            Text("▶", color = if (position < total) Color.White else Color.Gray)
        }
    }
}

// La barra de "en vivo": punto rojo si estamos en el aire, un texto y un botón.
// Sin texto (aún no conectado) solo se ve el botón "En vivo"
@Composable
private fun LiveBar(live: LiveUi, onAction: (LiveAction) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(Color.DarkGray.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (live.onAir) {
            Box(
                Modifier
                    .size(10.dp)
                    .background(OnAirRed, CircleShape)
            )
            Spacer(Modifier.width(8.dp))
        }
        live.text?.let { text ->
            Text(
                text = text,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
        live.action?.let { action ->
            TextButton(onClick = { onAction(action) }) {
                Text(action.label, color = LiveChordColor)
            }
        }
    }
}

private val OnAirRed = Color(0xFFE53935)

// Pantalla completa + pantalla siempre encendida mientras esta pantalla esté visible
@Composable
private fun LiveModeEffect() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        view.keepScreenOn = true
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            view.keepScreenOn = false
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
