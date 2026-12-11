package dev.oscarsoria.ensayo.ui.compartido

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.chordpro.Transposer
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.util.EventDates
import dev.oscarsoria.ensayo.ui.components.EventDatePickerDialog

// Como el detalle de un setlist tuyo. Si eres lector no hay botones de editar;
// si eres EDITOR puedes reordenar, quitar canciones y cambiar la fecha
// (añadir canciones nuevas, no: tienen que ser del dueño)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompartidoScreen(
    onBack: () -> Unit,
    onSongClick: (setlistId: String, songId: String) -> Unit,
    onLiveMode: (setlistId: String, songId: String) -> Unit,
    onNotes: (setlistId: String, name: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CompartidoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val left by viewModel.left.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    var confirmLeave by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val success = uiState as? CompartidoUiState.Success

    // Al salirte del setlist, volvemos solos a la lista
    LaunchedEffect(left) { if (left) onBack() }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(success?.setlist?.name ?: "", maxLines = 1)
                        success?.setlist?.let { setlist ->
                            val date = setlist.date?.let { " · ${EventDates.format(it)}" } ?: ""
                            val role = if (setlist.canEdit) " · Puedes editar" else ""
                            Text(
                                "De ${setlist.ownerName}$date$role",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), "Volver")
                    }
                },
                actions = {
                    if (success != null && success.setlist.canEdit) {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(painterResource(R.drawable.ic_event), "Cambiar fecha")
                        }
                    }
                    if (success != null) {
                        IconButton(
                            onClick = { onNotes(viewModel.setlistId, success.setlist.name) }
                        ) {
                            Icon(painterResource(R.drawable.ic_edit_note), "Notas del grupo")
                        }
                        TextButton(onClick = { confirmLeave = true }) { Text("Salir") }
                    }
                    if (success != null && success.items.isNotEmpty()) {
                        val firstId = success.items.first().song.id
                        TextButton(onClick = { onLiveMode(viewModel.setlistId, firstId) }) {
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
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // Barrita de "guardando..." mientras el servidor responde
            if (isSaving) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            CompartidoContent(
                uiState = uiState,
                onSongClick = { songId -> onSongClick(viewModel.setlistId, songId) },
                onMoveUp = viewModel::moveUp,
                onMoveDown = viewModel::moveDown,
                onRemove = viewModel::removeSong
            )
        }
    }

    if (showDatePicker && success != null) {
        EventDatePickerDialog(
            initialMillis = success.setlist.date,
            onConfirm = { millis ->
                viewModel.setDate(millis)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
            onClear = success.setlist.date?.let {
                {
                    viewModel.setDate(null)
                    showDatePicker = false
                }
            }
        )
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text("¿Salir de este setlist?") },
            text = {
                Text("Dejarás de verlo. Para volver, el dueño tendrá que invitarte otra vez.")
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmLeave = false
                    viewModel.leave()
                }) { Text("Salir") }
            },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text("Cancelar") } }
        )
    }

    message?.let {
        AlertDialog(
            onDismissRequest = viewModel::dismissMessage,
            text = { Text(it) },
            confirmButton = { TextButton(onClick = viewModel::dismissMessage) { Text("Aceptar") } }
        )
    }
}

@Composable
fun CompartidoContent(
    uiState: CompartidoUiState,
    onSongClick: (String) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        CompartidoUiState.Loading -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        CompartidoUiState.NotFound -> Box(modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
            Text(
                "Este setlist ya no está compartido contigo.",
                textAlign = TextAlign.Center
            )
        }
        is CompartidoUiState.Success -> if (uiState.items.isEmpty()) {
            Box(modifier.fillMaxSize(), Alignment.Center) {
                Text("Este setlist todavía no tiene canciones.")
            }
        } else {
            val canEdit = uiState.setlist.canEdit
            val lastIndex = uiState.items.lastIndex
            LazyColumn(modifier = modifier.fillMaxSize()) {
                itemsIndexed(uiState.items, key = { _, item -> item.song.id }) { index, item ->
                    Column {
                        ListItem(
                            leadingContent = { Text("${index + 1}.") },
                            headlineContent = { Text(item.song.title) },
                            supportingContent = { Text(sharedKeyLabel(item)) },
                            trailingContent = {
                                if (canEdit) {
                                    EditButtons(
                                        canMoveUp = index > 0,
                                        canMoveDown = index < lastIndex,
                                        onMoveUp = { onMoveUp(index) },
                                        onMoveDown = { onMoveDown(index) },
                                        onRemove = { onRemove(item.song.id) }
                                    )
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
private fun EditButtons(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    Row {
        IconButton(onClick = onMoveUp, enabled = canMoveUp) {
            Icon(painterResource(R.drawable.ic_arrow_upward), "Subir")
        }
        IconButton(onClick = onMoveDown, enabled = canMoveDown) {
            Icon(painterResource(R.drawable.ic_arrow_downward), "Bajar")
        }
        TextButton(onClick = onRemove) { Text("Quitar") }
    }
}

private fun sharedKeyLabel(item: SetlistItem): String {
    val key = Transposer.transposeChord(item.song.musicalKey, item.semitones)
    val artist = item.song.artist.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""
    return "Tono: $key$artist"
}
