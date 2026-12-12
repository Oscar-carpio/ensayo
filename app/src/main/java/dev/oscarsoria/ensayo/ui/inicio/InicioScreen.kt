package dev.oscarsoria.ensayo.ui.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.live.ActiveLive
import dev.oscarsoria.ensayo.domain.model.Invitation
import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.model.UpcomingEvent
import dev.oscarsoria.ensayo.domain.util.EventDates
import dev.oscarsoria.ensayo.ui.components.UserAvatar
import dev.oscarsoria.ensayo.ui.directo.LiveFollow

@Composable
fun InicioScreen(
    onEventClick: (String) -> Unit,
    onSongClick: (String) -> Unit,
    onGoToSetlists: () -> Unit,
    onQuickSetlistClick: (QuickSetlist) -> Unit,
    onJoinLive: (ActiveLive) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InicioViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val liveSessions by viewModel.liveSessions.collectAsStateWithLifecycle()
    InicioContent(
        state = state,
        liveSessions = liveSessions,
        onJoinLive = onJoinLive,
        onEventClick = onEventClick,
        onSongClick = onSongClick,
        onGoToSetlists = onGoToSetlists,
        onQuickSetlistClick = onQuickSetlistClick,
        modifier = modifier
    )
}

@Composable
fun InicioContent(
    state: InicioUiState,
    liveSessions: List<ActiveLive>,
    onJoinLive: (ActiveLive) -> Unit,
    onEventClick: (String) -> Unit,
    onSongClick: (String) -> Unit,
    onGoToSetlists: () -> Unit,
    onQuickSetlistClick: (QuickSetlist) -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.isLoading) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text(state.greeting, style = MaterialTheme.typography.headlineMedium)
            Text(
                "${state.songCount} canciones en tu repertorio",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Lo primero: si alguien está tocando en directo, "Unirse"
        liveSessions.forEach { session ->
            LiveBanner(session, onJoin = { onJoinLive(session) })
        }

        // El aviso solo sale si alguien te ha invitado a su setlist
        if (state.invitations.isNotEmpty()) {
            InvitationsBanner(
                title = state.invitationsTitle,
                invitations = state.invitations,
                onClick = onGoToSetlists
            )
        }

        SectionTitle("Acceso rápido")
        if (state.quickSetlists.isEmpty()) {
            Text(
                "Marca setlists con la estrella en Setlists y los tendrás aquí a un toque.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.quickSetlists, key = { it.id }) { setlist ->
                    QuickSetlistCard(setlist, onClick = { onQuickSetlistClick(setlist) })
                }
            }
        }

        SectionTitle("Próximo evento")
        val next = state.nextEvent
        if (next != null) {
            NextEventCard(next, onClick = { onEventClick(next.setlist.id) })
        } else {
            NoEventsCard(onGoToSetlists)
        }

        if (state.laterEvents.isNotEmpty()) {
            SectionTitle("Más adelante")
            state.laterEvents.forEach { event ->
                EventRow(event, onClick = { onEventClick(event.setlist.id) })
            }
        }

        SectionTitle("Tus favoritas")
        if (state.favorites.isEmpty()) {
            Text(
                "Marca canciones con la estrella en Repertorio y aparecerán aquí.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.favorites, key = { it.id }) { song ->
                    FavoriteCard(song, onClick = { onSongClick(song.id) })
                }
            }
        }
    }
}

// Tarjeta ámbar: "Tienes 2 invitaciones · Lidia te invita a Domingo"
@Composable
private fun InvitationsBanner(title: String, invitations: List<Invitation>, onClick: () -> Unit) {
    val first = invitations.first()
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_group), contentDescription = null)
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${first.ownerName} te invita a «${first.setlistName}»",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text("Ver", style = MaterialTheme.typography.labelLarge)
        }
    }
}

// Tarjeta roja: "En directo: Domingo · Dirige Ana · 3 conectados   [Unirse]"
@Composable
private fun LiveBanner(session: ActiveLive, onJoin: () -> Unit) {
    Card(
        onClick = onJoin,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            UserAvatar(avatar = session.leaderAvatar, name = session.leaderName)
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    "En directo: ${session.setlistName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    liveSubtitle(session),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(onClick = onJoin) { Text("Unirse") }
        }
    }
}

private fun liveSubtitle(session: ActiveLive): String {
    val who = if (session.leaderOnline) {
        "Dirige ${session.leaderName}"
    } else {
        "${session.leaderName} se ha desconectado"
    }
    return "$who · ${LiveFollow.connectedLabel(session.musicians)}"
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 8.dp)
    )
}

// La tarjeta grande del evento más cercano
@Composable
private fun NextEventCard(event: UpcomingEvent, onClick: () -> Unit) {
    val date = event.setlist.date ?: return
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                EventDates.relativeLabel(date),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                event.setlist.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${EventDates.format(date)} · ${songsLabel(event.songCount)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun NoEventsCard(onGoToSetlists: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("No tienes eventos próximos.", style = MaterialTheme.typography.titleMedium)
            Text(
                "Ponle fecha a un setlist (un concierto, un ensayo, una boda...) " +
                    "y aparecerá aquí.",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedButton(onClick = onGoToSetlists) { Text("Ir a Setlists") }
        }
    }
}

@Composable
private fun EventRow(event: UpcomingEvent, onClick: () -> Unit) {
    val date = event.setlist.date ?: return
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            DateBadge(date)
            Column(Modifier.padding(start = 12.dp)) {
                Text(event.setlist.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${EventDates.relativeLabel(date)} · ${songsLabel(event.songCount)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// El "calendario" pequeño: día grande y mes debajo
@Composable
private fun DateBadge(millis: Long) {
    Column(
        modifier = Modifier
            .size(48.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            EventDates.dayOfMonth(millis),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
        Text(
            EventDates.monthShort(millis),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

// Tarjeta de un setlist con estrella. Los compartidos llevan el icono de grupo
@Composable
private fun QuickSetlistCard(setlist: QuickSetlist, onClick: () -> Unit) {
    val subtitle = when {
        setlist.ownerName != null -> "De ${setlist.ownerName}"
        setlist.date != null -> EventDates.format(setlist.date)
        else -> "Sin fecha"
    }
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        modifier = Modifier.width(160.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Icon(
                painterResource(
                    if (setlist.isShared) R.drawable.ic_group else R.drawable.ic_queue_music
                ),
                contentDescription = null
            )
            Text(
                setlist.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FavoriteCard(song: Song, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(16.dp), modifier = Modifier.width(140.dp)) {
        Column(Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    song.musicalKey,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                song.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

private fun songsLabel(count: Int): String = if (count == 1) "1 canción" else "$count canciones"
