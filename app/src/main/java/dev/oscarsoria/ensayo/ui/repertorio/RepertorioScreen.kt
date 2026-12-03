package dev.oscarsoria.ensayo.ui.repertorio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.model.Song
import dev.oscarsoria.ensayo.domain.search.SongSort

@Composable
fun RepertorioScreen(
    onSongClick: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RepertorioViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Box(modifier = modifier.fillMaxSize()) {
        RepertorioContent(
            uiState = uiState,
            onQueryChange = viewModel::onQueryChange,
            onKeySelected = viewModel::onKeySelected,
            onToggleOnlyFavorites = viewModel::onToggleOnlyFavorites,
            onToggleFavorite = viewModel::onToggleFavorite,
            onCycleSort = viewModel::onCycleSort,
            onSongClick = onSongClick,
            modifier = Modifier.fillMaxSize()
        )
        ExtendedFloatingActionButton(
            onClick = onAddClick,
            icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
            text = { Text("Nueva") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }
}

@Composable
fun RepertorioContent(
    uiState: RepertorioUiState,
    onQueryChange: (String) -> Unit,
    onKeySelected: (String) -> Unit,
    onToggleOnlyFavorites: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCycleSort: () -> Unit,
    onSongClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        RepertorioUiState.Loading -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        RepertorioUiState.Empty -> CenteredText("Todavía no hay canciones", modifier)
        is RepertorioUiState.Error -> CenteredText(uiState.message, modifier)
        is RepertorioUiState.Success -> SongList(
            state = uiState,
            onQueryChange = onQueryChange,
            onKeySelected = onKeySelected,
            onToggleOnlyFavorites = onToggleOnlyFavorites,
            onToggleFavorite = onToggleFavorite,
            onCycleSort = onCycleSort,
            onSongClick = onSongClick,
            modifier = modifier
        )
    }
}

@Composable
private fun SongList(
    state: RepertorioUiState.Success,
    onQueryChange: (String) -> Unit,
    onKeySelected: (String) -> Unit,
    onToggleOnlyFavorites: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCycleSort: () -> Unit,
    onSongClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            placeholder = { Text("Busca por título, artista o letra") },
            leadingIcon = {
                Icon(painterResource(R.drawable.ic_search), contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    // Marcado cuando no es el orden normal (A-Z), para que se note
                    selected = state.sort != SongSort.TITLE_ASC,
                    onClick = onCycleSort,
                    label = { Text(state.sort.label) },
                    leadingIcon = {
                        Icon(
                            painterResource(R.drawable.ic_sort),
                            contentDescription = "Cambiar orden",
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                )
            }
            item {
                FilterChip(
                    selected = state.onlyFavorites,
                    onClick = onToggleOnlyFavorites,
                    label = { Text("Favoritas") },
                    leadingIcon = {
                        Icon(
                            painterResource(R.drawable.ic_star),
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                )
            }
            items(state.availableKeys) { key ->
                FilterChip(
                    selected = key == state.selectedKey,
                    onClick = { onKeySelected(key) },
                    label = { Text(key) }
                )
            }
        }
        if (state.songs.isEmpty()) {
            CenteredText("Sin resultados")
        } else {
            // Espacio abajo para que el botón "Nueva" no tape la última canción
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp)
            ) {
                if (state.showFavoritesSection) {
                    val favorites = state.songs.filter { it.id in state.favoriteIds }
                    item(key = "header-favorites") { SectionHeader("Favoritas") }
                    songItems(favorites, "fav", state, onToggleFavorite, onSongClick)
                    item(key = "header-all") { SectionHeader("Todas las canciones") }
                }
                songItems(state.songs, "all", state, onToggleFavorite, onSongClick)
            }
        }
    }
}

// Una canción puede salir dos veces (en Favoritas y en Todas): el prefijo hace única cada clave
private fun LazyListScope.songItems(
    songs: List<Song>,
    prefix: String,
    state: RepertorioUiState.Success,
    onToggleFavorite: (String) -> Unit,
    onSongClick: (String) -> Unit
) {
    items(songs, key = { "$prefix-${it.id}" }) { song ->
        SongRow(
            song = song,
            isFavorite = song.id in state.favoriteIds,
            snippet = state.snippets[song.id],
            onClick = { onSongClick(song.id) },
            onToggleFavorite = { onToggleFavorite(song.id) }
        )
    }
}

@Composable
private fun SongRow(
    song: Song,
    isFavorite: Boolean,
    snippet: String?,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    ListItem(
        leadingContent = { KeyBadge(song.musicalKey) },
        headlineContent = {
            Text(
                song.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        supportingContent = {
            Column {
                if (song.artist.isNotBlank()) Text(song.artist, maxLines = 1)
                // Si la encontraste por la letra, te enseña la línea
                snippet?.let {
                    Text(
                        "«$it»",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                song.bpm?.let { InfoChip("$it BPM") }
            }
        },
        trailingContent = {
            IconButton(onClick = onToggleFavorite) {
                if (isFavorite) {
                    Icon(
                        painterResource(R.drawable.ic_star),
                        contentDescription = "Quitar de favoritas",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                } else {
                    Icon(painterResource(R.drawable.ic_star_border), "Marcar como favorita")
                }
            }
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
}

// El "cuadrado de color" con el tono, en lugar de la carátula del disco
@Composable
private fun KeyBadge(musicalKey: String) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            musicalKey,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1
        )
    }
}

@Composable
private fun InfoChip(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier
            .padding(top = 4.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun CenteredText(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text)
    }
}
