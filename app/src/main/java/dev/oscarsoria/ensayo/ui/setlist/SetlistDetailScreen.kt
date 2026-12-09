package dev.oscarsoria.ensayo.ui.setlist

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.chordpro.Transposer
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.util.EventDates
import dev.oscarsoria.ensayo.ui.components.EventDatePickerDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetlistDetailScreen(
    onBack: () -> Unit,
    onSongClick: (String) -> Unit,
    onLiveMode: (setlistId: String, songId: String) -> Unit,
    onMusicians: (setlistId: String, name: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SetlistDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val success = uiState as? SetlistDetailUiState.Success
    val context = LocalContext.current

    // Escucha los eventos de compartir mientras la pantalla está abierta
    LaunchedEffect(Unit) {
        viewModel.shareEvents.collect { event ->
            when (event) {
                is ShareEvent.Ready -> shareSetlistFile(context, event.uri)
                ShareEvent.Failed ->
                    Toast.makeText(context, "No se pudo exportar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(success?.setlist?.name ?: "")
                        success?.setlist?.date?.let { date ->
                            Text(
                                EventDates.format(date),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                },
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
                    if (success != null) {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(painterResource(R.drawable.ic_event), "Cambiar fecha")
                        }
                        IconButton(onClick = viewModel::export) {
                            Icon(painterResource(R.drawable.ic_share), "Exportar archivo")
                        }
                        IconButton(
                            onClick = { onMusicians(success.setlist.id, success.setlist.name) }
                        ) {
                            Icon(painterResource(R.drawable.ic_group), "Compartir con músicos")
                        }
                    }
                    if (success != null && success.items.isNotEmpty()) {
                        val firstId = success.items.first().song.id
                        TextButton(onClick = { onLiveMode(success.setlist.id, firstId) }) {
                            Icon(
                                painterResource(R.drawable.ic_play_arrow),
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize)
                            )
                            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                            Text("Directo")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (success != null) {
                ExtendedFloatingActionButton(onClick = { showAddDialog = true }) {
                    Text("+ Canción")
                }
            }
        }
    ) { innerPadding ->
        SetlistDetailContent(
            uiState = uiState,
            onSongClick = onSongClick,
            onRemove = viewModel::removeSong,
            onMoveUp = viewModel::moveUp,
            onMoveDown = viewModel::moveDown,
            modifier = Modifier.padding(innerPadding)
        )
    }

    if (showDatePicker && success != null) {
        EventDatePickerDialog(
            initialMillis = success.setlist.date,
            onConfirm = { millis ->
                viewModel.setDate(millis)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
            // Solo ofrecemos "Quitar fecha" si ya tiene una
            onClear = success.setlist.date?.let {
                {
                    viewModel.setDate(null)
                    showDatePicker = false
                }
            }
        )
    }

    if (showAddDialog && success != null) {
        AddSongDialog(
            songs = success.availableSongs,
            onSongSelected = viewModel::addSong,
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun SetlistDetailContent(
    uiState: SetlistDetailUiState,
    onSongClick: (String) -> Unit,
    onRemove: (String) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        SetlistDetailUiState.Loading -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        SetlistDetailUiState.NotFound -> Box(modifier.fillMaxSize(), Alignment.Center) {
            Text("Setlist no encontrado")
        }
        is SetlistDetailUiState.Success -> if (uiState.items.isEmpty()) {
            Box(modifier.fillMaxSize(), Alignment.Center) {
                Text(
                    text = "Este setlist está vacío.\nAñade canciones con «+ Canción».",
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val lastIndex = uiState.items.lastIndex
            LazyColumn(modifier = modifier.fillMaxSize()) {
                itemsIndexed(uiState.items, key = { _, item -> item.song.id }) { index, item ->
                    Column {
                        ListItem(
                            leadingContent = { Text("${index + 1}.") },
                            headlineContent = { Text(item.song.title) },
                            supportingContent = { Text(keyLabel(item)) },
                            trailingContent = {
                                Row {
                                    IconButton(
                                        onClick = { onMoveUp(index) },
                                        enabled = index > 0
                                    ) {
                                        Icon(painterResource(R.drawable.ic_arrow_upward), "Subir")
                                    }
                                    IconButton(
                                        onClick = { onMoveDown(index) },
                                        enabled = index < lastIndex
                                    ) {
                                        Icon(painterResource(R.drawable.ic_arrow_downward), "Bajar")
                                    }
                                    TextButton(onClick = { onRemove(item.song.id) }) {
                                        Text("Quitar")
                                    }
                                }
                            },
                            modifier = Modifier.clickable { onSongClick(item.song.id) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun AddSongDialog(
    songs: List<Song>,
    onSongSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir canción") },
        text = {
            if (songs.isEmpty()) {
                Text("Todas las canciones ya están en este setlist.")
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(songs, key = { it.id }) { song ->
                        ListItem(
                            headlineContent = { Text(song.title) },
                            supportingContent = { Text("Tono: ${song.musicalKey}") },
                            modifier = Modifier.clickable { onSongSelected(song.id) }
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

private fun keyLabel(item: SetlistItem): String {
    val key = Transposer.transposeChord(item.song.musicalKey, item.semitones)
    return when {
        item.semitones > 0 -> "Tono: $key (+${item.semitones})"
        item.semitones < 0 -> "Tono: $key (${item.semitones})"
        else -> "Tono: $key"
    }
}

// Abre el menú de compartir de Android (WhatsApp, Gmail, Drive...)
private fun shareSetlistFile(context: Context, uri: Uri) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_STREAM, uri)
        // Permiso temporal para que la otra app pueda leer el archivo
        clipData = ClipData.newRawUri("", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Compartir setlist"))
}
