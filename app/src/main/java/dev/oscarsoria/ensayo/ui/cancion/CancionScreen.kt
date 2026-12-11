package dev.oscarsoria.ensayo.ui.cancion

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.chordpro.ChordNotation
import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.chords.ChordLibrary
import dev.oscarsoria.ensayo.ui.acordes.ChordCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CancionScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onLiveMode: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CancionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val fontSize by viewModel.fontSize.collectAsStateWithLifecycle()
    val setlistChoices by viewModel.setlistChoices.collectAsStateWithLifecycle()
    val success = uiState as? CancionUiState.Success
    val song = success?.song
    var showSetlistPicker by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // "Añadida a 2 setlists" aparece abajo unos segundos
    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(song?.title ?: "") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), "Volver")
                    }
                },
                actions = {
                    TextButton(onClick = viewModel::decreaseFontSize) { Text("A−") }
                    TextButton(onClick = viewModel::increaseFontSize) { Text("A+") }
                    if (song != null && success?.canEdit == true) {
                        IconButton(onClick = { showSetlistPicker = true }) {
                            Icon(painterResource(R.drawable.ic_playlist_add), "Añadir a setlist")
                        }
                        TextButton(onClick = { onEdit(song.id) }) { Text("Editar") }
                    }
                }
            )
        }
    ) { innerPadding ->
        CancionContent(
            uiState = uiState,
            fontSize = fontSize,
            onTransposeDown = viewModel::transposeDown,
            onTransposeUp = viewModel::transposeUp,
            onResetTranspose = viewModel::resetTranspose,
            onToggleNotation = viewModel::toggleNotation,
            onLiveMode = { success?.let { onLiveMode(it.song.id, it.semitones) } },
            modifier = Modifier.padding(innerPadding)
        )
    }

    if (showSetlistPicker && song != null) {
        SetlistPickerSheet(
            songTitle = song.title,
            choices = setlistChoices,
            onSave = viewModel::saveSetlists,
            onDismiss = { showSetlistPicker = false }
        )
    }
}

@Composable
fun CancionContent(
    uiState: CancionUiState,
    fontSize: Int,
    onTransposeDown: () -> Unit,
    onTransposeUp: () -> Unit,
    onResetTranspose: () -> Unit,
    onToggleNotation: () -> Unit,
    onLiveMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        CancionUiState.Loading -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        CancionUiState.NotFound -> Box(modifier.fillMaxSize(), Alignment.Center) {
            Text("Canción no encontrada")
        }
        is CancionUiState.Success -> SongSheet(
            state = uiState,
            fontSize = fontSize,
            onTransposeDown = onTransposeDown,
            onTransposeUp = onTransposeUp,
            onResetTranspose = onResetTranspose,
            onToggleNotation = onToggleNotation,
            onLiveMode = onLiveMode,
            modifier = modifier
        )
    }
}

@Composable
private fun SongSheet(
    state: CancionUiState.Success,
    fontSize: Int,
    onTransposeDown: () -> Unit,
    onTransposeUp: () -> Unit,
    onResetTranspose: () -> Unit,
    onToggleNotation: () -> Unit,
    onLiveMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shift = if (state.semitones > 0) "+${state.semitones}" else "${state.semitones}"
    val keyLabel = if (state.semitones == 0) {
        "Tono: ${state.displayKey}"
    } else {
        "Tono: ${state.displayKey} ($shift)"
    }
    val notationLabel = if (state.notation == Notation.LATIN) "Ver C-D-E" else "Ver Do-Re-Mi"
    var showChords by rememberSaveable { mutableStateOf(false) }
    if (showChords) {
        SongChordsSheet(
            chords = state.chords,
            notation = state.notation,
            onDismiss = { showChords = false }
        )
    }
    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
        item {
            Column {
                Text(state.song.artist, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onTransposeDown) { Text("−1") }
                    Text(keyLabel, style = MaterialTheme.typography.bodyLarge)
                    TextButton(onClick = onTransposeUp) { Text("+1") }
                    if (state.semitones != 0) {
                        TextButton(onClick = onResetTranspose) { Text("Original") }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    state.song.bpm?.let {
                        Text("$it BPM", style = MaterialTheme.typography.bodyMedium)
                    }
                    TextButton(onClick = onToggleNotation) { Text(notationLabel) }
                }
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = onLiveMode) {
                        Icon(
                            painterResource(R.drawable.ic_play_arrow),
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text("Modo directo")
                    }
                    OutlinedButton(onClick = { showChords = true }) {
                        Icon(
                            painterResource(R.drawable.ic_grid_view),
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text("Acordes")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        items(state.lines) { line ->
            Column {
                if (line.chords.isNotEmpty()) {
                    Text(
                        text = line.chords,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = fontSize.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (line.lyrics.isNotBlank()) {
                    Text(
                        text = line.lyrics,
                        fontFamily = FontFamily.Monospace,
                        fontSize = fontSize.sp
                    )
                } else if (line.chords.isEmpty()) {
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SongChordsSheet(chords: List<String>, notation: Notation, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            "Acordes de la canción",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        if (chords.isEmpty()) {
            Text("Esta canción todavía no tiene acordes.", Modifier.padding(24.dp))
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(chords) { chord ->
                ChordCard(
                    name = ChordNotation.convertChord(chord, notation),
                    shape = ChordLibrary.find(chord),
                    modifier = Modifier.width(120.dp)
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
