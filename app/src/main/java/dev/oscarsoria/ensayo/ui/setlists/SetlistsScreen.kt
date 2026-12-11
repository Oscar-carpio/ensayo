package dev.oscarsoria.ensayo.ui.setlists

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import dev.oscarsoria.ensayo.domain.util.EventDates
import dev.oscarsoria.ensayo.ui.components.EventDatePickerDialog

@Composable
fun SetlistsScreen(
    onSetlistClick: (String) -> Unit,
    onSharedClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SetlistsViewModel = hiltViewModel()
) {
    val setlists by viewModel.setlists.collectAsStateWithLifecycle()
    val shared by viewModel.shared.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val importMessage by viewModel.importMessage.collectAsStateWithLifecycle()
    val invitations by viewModel.invitations.collectAsStateWithLifecycle()
    val invitationMessage by viewModel.invitationMessage.collectAsStateWithLifecycle()
    var showDialog by rememberSaveable { mutableStateOf(false) }

    // Abre el selector de archivos del sistema. "*/*" porque WhatsApp y Drive
    // no siempre marcan bien los .json; ya comprobamos nosotros el contenido.
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::importFile) }

    Box(modifier = modifier.fillMaxSize()) {
        SetlistsContent(
            setlists = setlists,
            shared = shared,
            invitations = invitations,
            onAccept = viewModel::accept,
            onDecline = viewModel::decline,
            favoriteIds = favoriteIds,
            onToggleFavorite = viewModel::toggleFavorite,
            onSharedClick = onSharedClick,
            query = query,
            onQueryChange = viewModel::onQueryChange,
            onImportClick = { importLauncher.launch(arrayOf("*/*")) },
            onSetlistClick = onSetlistClick,
            onDelete = viewModel::delete,
            modifier = Modifier.fillMaxSize()
        )
        ExtendedFloatingActionButton(
            onClick = { showDialog = true },
            icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
            text = { Text("Nuevo") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }

    if (showDialog) {
        NewSetlistDialog(
            onConfirm = { name, date ->
                viewModel.create(name, date)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }

    invitationMessage?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissInvitationMessage,
            title = { Text("Invitaciones") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissInvitationMessage) { Text("Aceptar") }
            }
        )
    }

    importMessage?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissImportMessage,
            title = { Text("Importar setlist") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissImportMessage) { Text("Aceptar") }
            }
        )
    }
}

@Composable
fun SetlistsContent(
    setlists: List<Setlist>,
    shared: List<SharedSetlist>,
    invitations: List<Invitation>,
    onAccept: (Invitation) -> Unit,
    onDecline: (Invitation) -> Unit,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onSharedClick: (String) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    onImportClick: () -> Unit,
    onSetlistClick: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Título a la izquierda y botón Importar a la derecha
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 16.dp)
        ) {
            Text(
                "Setlists",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onImportClick) {
                Icon(painterResource(R.drawable.ic_file_open), "Importar setlist")
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Busca un setlist") },
            leadingIcon = {
                Icon(painterResource(R.drawable.ic_search), contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
        if (invitations.isNotEmpty()) {
            InvitationsSection(invitations, onAccept, onDecline)
        }
        if (shared.isNotEmpty()) {
            SharedSection(shared, favoriteIds, onToggleFavorite, onSharedClick)
            Text(
                "Mis setlists",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp)
            )
        }
        when {
            setlists.isNotEmpty() ->
                SetlistList(setlists, favoriteIds, onToggleFavorite, onSetlistClick, onDelete)
            query.isBlank() -> CenteredMessage("Todavía no hay setlists.\nCrea uno con «Nuevo».")
            else -> CenteredMessage("Ningún setlist coincide con «$query».")
        }
    }
}

@Composable
private fun SetlistList(
    setlists: List<Setlist>,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onSetlistClick: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    // 88 dp abajo para que el botón «Nuevo» no tape el último setlist
    LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
        items(setlists, key = { it.id }) { setlist ->
            ListItem(
                headlineContent = { Text(setlist.name) },
                // Si tiene fecha, la enseña debajo del nombre
                supportingContent = { setlist.date?.let { Text(EventDates.format(it)) } },
                leadingContent = {
                    Icon(
                        painterResource(R.drawable.ic_queue_music),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FavoriteButton(
                            isFavorite = setlist.id in favoriteIds,
                            onClick = { onToggleFavorite(setlist.id) }
                        )
                        TextButton(onClick = { onDelete(setlist.id) }) { Text("Borrar") }
                    }
                },
                modifier = Modifier.clickable { onSetlistClick(setlist.id) }
            )
        }
    }
}

// Una tarjeta por invitación: "Domingo · De Lidia · 5 canciones" + Rechazar / Aceptar
@Composable
private fun InvitationsSection(
    invitations: List<Invitation>,
    onAccept: (Invitation) -> Unit,
    onDecline: (Invitation) -> Unit
) {
    Text(
        "Invitaciones (${invitations.size})",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(start = 16.dp)
    )
    invitations.forEach { invitation ->
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Column(Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp)) {
                Text(invitation.setlistName, style = MaterialTheme.typography.titleMedium)
                Text(invitationDetails(invitation), style = MaterialTheme.typography.bodySmall)
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = { onDecline(invitation) }) { Text("Rechazar") }
                    TextButton(onClick = { onAccept(invitation) }) { Text("Aceptar") }
                }
            }
        }
    }
}

// Pocos elementos: un Column normal basta (no hace falta otra LazyColumn)
@Composable
private fun SharedSection(
    shared: List<SharedSetlist>,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onSharedClick: (String) -> Unit
) {
    Text(
        "Compartidos conmigo",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 16.dp)
    )
    shared.forEach { setlist ->
        val date = setlist.date?.let { " · ${EventDates.format(it)}" } ?: ""
        ListItem(
            headlineContent = { Text(setlist.name) },
            supportingContent = {
                Text("De ${setlist.ownerName} · ${setlist.songCount} canciones$date")
            },
            leadingContent = {
                Icon(
                    painterResource(R.drawable.ic_group),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            },
            trailingContent = {
                FavoriteButton(
                    isFavorite = setlist.id in favoriteIds,
                    onClick = { onToggleFavorite(setlist.id) }
                )
            },
            modifier = Modifier.clickable { onSharedClick(setlist.id) }
        )
    }
}

// La misma estrella que en Repertorio: rellena si es favorito
@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        if (isFavorite) {
            Icon(
                painterResource(R.drawable.ic_star),
                contentDescription = "Quitar de acceso rápido",
                tint = MaterialTheme.colorScheme.secondary
            )
        } else {
            Icon(painterResource(R.drawable.ic_star_border), "Añadir a acceso rápido")
        }
    }
}

@Composable
private fun CenteredMessage(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, textAlign = TextAlign.Center)
    }
}

@Composable
private fun NewSetlistDialog(onConfirm: (String, Long?) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf<Long?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo setlist") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre (ej. Concierto en la plaza)") },
                    singleLine = true
                )
                OutlinedButton(onClick = { showDatePicker = true }) {
                    Icon(
                        painterResource(R.drawable.ic_event),
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(date?.let { EventDates.format(it) } ?: "Fecha (opcional)")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, date) }, enabled = name.isNotBlank()) {
                Text("Crear")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
    if (showDatePicker) {
        EventDatePickerDialog(
            initialMillis = date,
            onConfirm = { picked ->
                date = picked
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}
