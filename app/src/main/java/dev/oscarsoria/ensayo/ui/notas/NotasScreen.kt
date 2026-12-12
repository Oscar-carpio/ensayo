package dev.oscarsoria.ensayo.ui.notas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.model.SetlistNote
import dev.oscarsoria.ensayo.domain.util.NoteTime
import dev.oscarsoria.ensayo.ui.components.UserAvatar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotasScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotasViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // La nota que vas a borrar (null = no hay diálogo de confirmación)
    var toDelete by remember { mutableStateOf<SetlistNote?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Notas · ${state.setlistName}", maxLines = 1) },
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
                    if (!state.needsLogin) {
                        TextButton(onClick = viewModel::refresh) { Text("Actualizar") }
                    }
                }
            )
        }
    ) { innerPadding ->
        NotasContent(
            state = state,
            onDraftChange = viewModel::onDraftChange,
            onSend = viewModel::send,
            onDelete = { toDelete = it },
            onDismissMessage = viewModel::dismissMessage,
            modifier = Modifier.padding(innerPadding)
        )
    }

    toDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("¿Borrar esta nota?") },
            text = { Text("Desaparecerá para todo el grupo.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(note)
                    toDelete = null
                }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun NotasContent(
    state: NotasUiState,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onDelete: (SetlistNote) -> Unit,
    onDismissMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.needsLogin) {
        Box(modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
            Text(
                "Las notas del grupo se guardan en tu cuenta.\nEntra desde la pestaña Cuenta.",
                textAlign = TextAlign.Center
            )
        }
        return
    }
    // imePadding: cuando sale el teclado, la caja de escribir sube con él
    Column(modifier.fillMaxSize().imePadding()) {
        state.message?.let { message ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp)
            ) {
                Text(
                    message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onDismissMessage) { Text("Vale") }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.notes.isEmpty() -> Text(
                    "Todavía no hay notas.\nLo que acordéis en el ensayo, apuntadlo aquí " +
                        "y lo verá todo el grupo.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.notes, key = { it.id }) { note ->
                        NoteCard(note, onDelete = { onDelete(note) })
                    }
                }
            }
        }
        NoteInput(
            draft = state.draft,
            remaining = state.remaining,
            canSend = state.canSend,
            onDraftChange = onDraftChange,
            onSend = onSend
        )
    }
}

@Composable
private fun NoteCard(note: SetlistNote, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Guía 25: el avatar del autor (o sus iniciales) a la izquierda
                UserAvatar(
                    avatar = note.authorAvatar,
                    name = note.authorName,
                    size = 36.dp,
                    modifier = Modifier.padding(end = 12.dp)
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        note.authorName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        NoteTime.label(note.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // Solo sale si es tu nota o si el setlist es tuyo
                if (note.canDelete) {
                    TextButton(onClick = onDelete) { Text("Borrar") }
                }
            }
            Text(
                note.text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 4.dp, end = 8.dp)
            )
        }
    }
}

@Composable
private fun NoteInput(
    draft: String,
    remaining: Int,
    canSend: Boolean,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            placeholder = { Text("Escribe una nota para el grupo") },
            maxLines = 4,
            shape = RoundedCornerShape(24.dp),
            // El contador solo aparece cuando quedan menos de 100 letras
            supportingText = if (remaining < 100) {
                { Text("Quedan $remaining") }
            } else {
                null
            },
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onSend,
            enabled = canSend,
            modifier = Modifier.padding(start = 8.dp)
        ) { Text("Enviar") }
    }
}
