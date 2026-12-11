package dev.oscarsoria.ensayo.ui.musicos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.model.Member
import dev.oscarsoria.ensayo.domain.model.MemberRole
import dev.oscarsoria.ensayo.domain.model.Musician
import dev.oscarsoria.ensayo.domain.model.labels

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicosScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MusicosViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text("Músicos · ${state.setlistName}", maxLines = 1)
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
                }
            )
        }
    ) { innerPadding ->
        MusicosContent(
            state = state,
            onQueryChange = viewModel::onQueryChange,
            onAdd = viewModel::add,
            onRemove = viewModel::remove,
            onCanEditChange = viewModel::setCanEdit,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun MusicosContent(
    state: MusicosUiState,
    onQueryChange: (String) -> Unit,
    onAdd: (Musician) -> Unit,
    onRemove: (Member) -> Unit,
    onCanEditChange: (Member, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        state.needsLogin -> Box(modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
            Text(
                "Para compartir setlists necesitas una cuenta.\nEntra desde la pestaña Cuenta.",
                textAlign = TextAlign.Center
            )
        }
        state.isLoading -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                Text(
                    "Los músicos que añadas recibirán una invitación. Cuando la acepten " +
                        "verán este setlist y sus canciones. Si marcas «Editar», también " +
                        "podrán cambiar el orden, la fecha y quitar canciones.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Nombre o email completo") },
                    leadingIcon = {
                        Icon(painterResource(R.drawable.ic_search), contentDescription = null)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
            state.message?.let { message ->
                item {
                    Text(
                        message,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            if (state.isSearching) {
                item {
                    Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            items(state.newResults, key = { "result-${it.id}" }) { musician ->
                MusicianRow(musician) {
                    TextButton(onClick = { onAdd(musician) }) { Text("Añadir") }
                }
            }
            item {
                Text(
                    "Músicos (${state.members.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 4.dp)
                )
            }
            if (state.members.isEmpty()) {
                item {
                    Text(
                        "Todavía no lo has compartido con nadie.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            items(state.members, key = { "member-${it.musician.id}" }) { member ->
                MusicianRow(member.musician, pending = member.pending) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Pastilla marcada = puede editar; desmarcada = solo ver
                        FilterChip(
                            selected = member.role == MemberRole.EDITOR,
                            onClick = {
                                onCanEditChange(member, member.role != MemberRole.EDITOR)
                            },
                            label = { Text("Editar") }
                        )
                        TextButton(onClick = { onRemove(member) }) {
                            Text(if (member.pending) "Cancelar" else "Quitar")
                        }
                    }
                }
            }
        }
    }
}

// pending = true: debajo del nombre sale "Invitación pendiente" en color ámbar
@Composable
private fun MusicianRow(
    musician: Musician,
    pending: Boolean = false,
    action: @Composable () -> Unit
) {
    ListItem(
        leadingContent = {
            Icon(
                painterResource(R.drawable.ic_person),
                contentDescription = null,
                tint = if (pending) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        },
        headlineContent = { Text(musician.displayName) },
        supportingContent = {
            Column {
                if (pending) {
                    Text(
                        "Invitación pendiente",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                // "Voz · Guitarra — ca***@gmail.com"
                val instruments = musician.instruments.labels()
                Text(
                    if (instruments.isEmpty()) {
                        musician.maskedEmail
                    } else {
                        "$instruments — ${musician.maskedEmail}"
                    }
                )
            }
        },
        trailingContent = action
    )
}
