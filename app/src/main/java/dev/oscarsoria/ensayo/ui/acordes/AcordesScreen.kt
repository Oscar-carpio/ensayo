package dev.oscarsoria.ensayo.ui.acordes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.domain.chordpro.ChordNotation
import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.chords.ChordShape
import dev.oscarsoria.ensayo.domain.chords.ChordType

@Composable
fun AcordesScreen(modifier: Modifier = Modifier, viewModel: AcordesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AcordesContent(
        state = state,
        onTypeSelected = viewModel::onTypeSelected,
        onChordClick = viewModel::onChordClick,
        onToggleNotation = viewModel::toggleNotation,
        modifier = modifier
    )
    state.selected?.let { shape ->
        ChordDetailSheet(
            shape = shape,
            notation = state.notation,
            onDismiss = viewModel::onDismissDetail
        )
    }
}

@Composable
fun AcordesContent(
    state: AcordesUiState,
    onTypeSelected: (ChordType?) -> Unit,
    onChordClick: (ChordShape) -> Unit,
    onToggleNotation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notationLabel = if (state.notation == Notation.LATIN) "Ver C-D-E" else "Ver Do-Re-Mi"
    Column(modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Acordes", style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = onToggleNotation) { Text(notationLabel) }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = state.selectedType == null,
                    onClick = { onTypeSelected(null) },
                    label = { Text("Todos") }
                )
            }
            items(ChordType.entries) { type ->
                FilterChip(
                    selected = state.selectedType == type,
                    onClick = { onTypeSelected(type) },
                    label = { Text(type.label) }
                )
            }
        }
        // Adaptive: caben tantas columnas como quepan de 96 dp (3 en un móvil, más en tablet)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 96.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.chords, key = { it.name }) { shape ->
                ChordCard(
                    name = ChordNotation.convertChord(shape.name, state.notation),
                    shape = shape,
                    onClick = { onChordClick(shape) }
                )
            }
        }
    }
}
