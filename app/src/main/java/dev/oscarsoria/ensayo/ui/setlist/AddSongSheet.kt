package dev.oscarsoria.ensayo.ui.setlist

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.chordpro.renderChordPro
import dev.oscarsoria.ensayo.domain.chordpro.renderKey
import dev.oscarsoria.ensayo.domain.model.Song

/**
 * Hoja de abajo para meter canciones en el setlist.
 * - Arriba un buscador (título, artista o letra).
 * - El botón + añade la canción directamente.
 * - Si tocas la fila, ves la letra antes de decidir.
 * La hoja no se cierra al añadir: puedes meter varias seguidas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSongSheet(
    state: SetlistDetailUiState.Success,
    query: String,
    onQueryChange: (String) -> Unit,
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit
) {
    // Abierta del todo: con el teclado fuera, media hoja se queda muy pequeña
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Solo guardamos el id: si la canción ya no está disponible, volvemos a la lista
    var previewId by rememberSaveable { mutableStateOf<String?>(null) }
    val preview = state.searchResults.firstOrNull { it.song.id == previewId }?.song
    val context = LocalContext.current
    val add = { song: Song ->
        onAdd(song.id)
        previewId = null
        Toast.makeText(context, "«${song.title}» añadida", Toast.LENGTH_SHORT).show()
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        if (preview != null) {
            SongPreview(
                song = preview,
                notation = state.notation,
                onBack = { previewId = null },
                onAdd = { add(preview) }
            )
        } else {
            SongSearchList(
                state = state,
                query = query,
                onQueryChange = onQueryChange,
                onPreview = { previewId = it.id },
                onAdd = add
            )
        }
    }
}

@Composable
private fun SongSearchList(
    state: SetlistDetailUiState.Success,
    query: String,
    onQueryChange: (String) -> Unit,
    onPreview: (Song) -> Unit,
    onAdd: (Song) -> Unit
) {
    Column {
        Text(
            "Añadir canciones",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Título, artista o un trozo de letra") },
            leadingIcon = {
                Icon(painterResource(R.drawable.ic_search), contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
        when {
            state.availableCount == 0 -> EmptyText("Todas tus canciones ya están en este setlist.")
            state.searchResults.isEmpty() -> EmptyText("Ninguna canción coincide con «$query».")
            else -> LazyColumn(
                modifier = Modifier.heightIn(max = 480.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(state.searchResults, key = { it.song.id }) { match ->
                    SongMatchRow(
                        match = match,
                        onClick = { onPreview(match.song) },
                        onAdd = { onAdd(match.song) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SongMatchRow(match: SongMatch, onClick: () -> Unit, onAdd: () -> Unit) {
    val song = match.song
    ListItem(
        headlineContent = { Text(song.title) },
        supportingContent = {
            // Si se encontró por la letra, enseñamos esa línea; si no, tono y artista
            val text = match.snippet?.let { "«$it»" }
                ?: listOf("Tono: ${song.musicalKey}", song.artist)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
            Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        trailingContent = {
            IconButton(onClick = onAdd) {
                Icon(painterResource(R.drawable.ic_add), "Añadir «${song.title}»")
            }
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
}

// Vista previa: la letra con acordes (sin transportar) y el botón Añadir
@Composable
private fun SongPreview(song: Song, notation: Notation, onBack: () -> Unit, onAdd: () -> Unit) {
    // remember: no volvemos a procesar el ChordPro en cada recomposición
    val lines = remember(song.id, song.content, notation) {
        renderChordPro(song.content, 0, notation)
    }
    Column(Modifier.padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), "Volver a la lista")
            }
            Column(Modifier.weight(1f)) {
                Text(song.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    listOf("Tono: ${renderKey(song.musicalKey, 0, notation)}", song.artist)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .heightIn(max = 400.dp)
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(lines) { line ->
                Column {
                    if (line.chords.isNotEmpty()) {
                        Text(
                            line.chords,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (line.lyrics.isNotBlank()) {
                        Text(line.lyrics, fontFamily = FontFamily.Monospace)
                    } else if (line.chords.isEmpty()) {
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            TextButton(onClick = onBack) { Text("Volver") }
            Button(onClick = onAdd) { Text("Añadir al setlist") }
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(text, modifier = Modifier.padding(24.dp))
}
