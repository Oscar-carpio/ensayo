package dev.oscarsoria.ensayo.ui.afinador

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.tuner.TunerReading
import dev.oscarsoria.ensayo.domain.tuner.Tuning
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AfinadorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AfinadorViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    // Escucha solo mientras la pantalla está delante: si sales o bloqueas el móvil,
    // se apaga el micrófono (onPauseOrDispose)
    LifecycleResumeEffect(hasPermission) {
        if (hasPermission) viewModel.start()
        onPauseOrDispose { viewModel.stop() }
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AfinadorContent(
        state = state,
        hasPermission = hasPermission,
        onRequestPermission = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
        onTuningSelected = viewModel::onTuningSelected,
        onRetry = viewModel::start,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
fun AfinadorContent(
    state: AfinadorUiState,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onTuningSelected: (Tuning?) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(start = 4.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), "Volver")
            }
            Text("Afinador", style = MaterialTheme.typography.titleLarge)
        }
        TuningSelector(selected = state.tuning, onSelected = onTuningSelected)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                !hasPermission -> PermissionRequest(onRequestPermission)
                state.error != null -> {
                    Text(state.error, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onRetry) { Text("Reintentar") }
                }
                else -> TunerDisplay(state)
            }
        }
    }
}

@Composable
private fun TuningSelector(selected: Tuning?, onSelected: (Tuning?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(Tuning.ALL) { tuning ->
            FilterChip(
                selected = selected == tuning,
                onClick = { onSelected(tuning) },
                label = { Text(tuning.name) }
            )
        }
        item {
            FilterChip(
                selected = selected == null,
                onClick = { onSelected(null) },
                label = { Text("Cromático") }
            )
        }
    }
}

@Composable
private fun PermissionRequest(onRequestPermission: () -> Unit) {
    Spacer(Modifier.height(48.dp))
    Text(
        "Para afinar, Ensayo necesita escuchar tu instrumento con el micrófono. " +
            "No se graba ni se guarda nada.",
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(16.dp))
    Button(onClick = onRequestPermission) { Text("Permitir micrófono") }
    Spacer(Modifier.height(12.dp))
    Text(
        "Si ya lo denegaste, actívalo en Ajustes › Aplicaciones › Ensayo › Permisos.",
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun TunerDisplay(state: AfinadorUiState) {
    val reading = state.reading
    val inTuneColor = MaterialTheme.colorScheme.tertiary
    val offColor = MaterialTheme.colorScheme.secondary
    val noteColor = when {
        reading == null -> MaterialTheme.colorScheme.onSurfaceVariant
        reading.isInTune -> inTuneColor
        else -> MaterialTheme.colorScheme.onSurface
    }

    TunerGauge(
        cents = reading?.cents,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        inTuneColor = inTuneColor,
        needleColor = if (reading?.isInTune == true) inTuneColor else offColor,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    Text(
        reading?.note?.name ?: "–",
        fontSize = 88.sp,
        fontWeight = FontWeight.Bold,
        color = noteColor
    )
    Text(
        reading?.let { "${it.note.solfege} · ${formatFrequency(it.frequency)}" }
            ?: if (state.isListening) "Toca una cuerda" else "",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))
    Text(
        reading?.let { advice(it) } ?: "",
        style = MaterialTheme.typography.titleLarge,
        color = noteColor
    )
    state.tuning?.let { tuning ->
        Spacer(Modifier.height(32.dp))
        StringsRow(tuning, state.activeString, reading?.isInTune == true)
    }
}

// Las cuerdas de la afinación; la que suena se resalta (verde si está afinada)
@Composable
private fun StringsRow(tuning: Tuning, active: Int?, inTune: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        tuning.strings.forEachIndexed { index, note ->
            val isActive = index == active
            val background: Color
            val content: Color
            if (isActive && inTune) {
                background = MaterialTheme.colorScheme.tertiary
                content = MaterialTheme.colorScheme.onTertiary
            } else if (isActive) {
                background = MaterialTheme.colorScheme.secondary
                content = MaterialTheme.colorScheme.onSecondary
            } else {
                background = MaterialTheme.colorScheme.surfaceVariant
                content = MaterialTheme.colorScheme.onSurfaceVariant
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(background),
                contentAlignment = Alignment.Center
            ) {
                Text(note.name, color = content, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun advice(reading: TunerReading): String {
    val cents = reading.cents.roundToInt()
    return when {
        reading.isInTune -> "¡Afinado!"
        cents > 0 -> "+$cents cents · afloja"
        else -> "$cents cents · aprieta"
    }
}

private fun formatFrequency(hz: Float): String = String.format(Locale.US, "%.1f Hz", hz)
