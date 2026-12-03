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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.chordpro.ChordNotation
import dev.oscarsoria.ensayo.domain.chordpro.Notation
import dev.oscarsoria.ensayo.domain.chords.ChordShape
import dev.oscarsoria.ensayo.domain.chords.ChordType

@Composable
fun AcordesScreen(
    instrument: ChordInstrument,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AcordesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AcordesContent(
        state = state,
        onTypeSelected = viewModel::onTypeSelected,
        onChordClick = viewModel::onChordClick,
        onToggleNotation = viewModel::toggleNotation,
        instrument = instrument,
        onBack = onBack,
        modifier = modifier
    )
    state.selected?.let { shape ->
        ChordDetailSheet(
            shape = shape,
            notation = state.notation,
            onDismiss = viewModel::onDismissDetail,
            instrument = instrument
        )
    }
}

@Composable
fun AcordesContent(
    state: AcordesUiState,
    onTypeSelected: (ChordType?) -> Unit,
    onChordClick: (ChordShape) -> Unit,
    onToggleNotation: () -> Unit,
    instrument: ChordInstrument,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notationLabel = if (state.notation == Notation.LATIN) "Ver C-D-E" else "Ver Do-Re-Mi"
    Column(modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 8.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), "Volver")
            }
            Text(
                instrument.title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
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
        // Adaptive: caben tantas columnas como quepan (3 de guitarra en un móvil, 2 de piano,
        // que es más ancho; en tablet, más)
        val minCell = if (instrument == ChordInstrument.PIANO) 150.dp else 96.dp
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = minCell),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.chords, key = { it.name }) { shape ->
                ChordCard(
                    name = ChordNotation.convertChord(shape.name, state.notation),
                    shape = shape,
                    instrument = instrument,
                    onClick = { onChordClick(shape) }
                )
            }
        }
    }
}
