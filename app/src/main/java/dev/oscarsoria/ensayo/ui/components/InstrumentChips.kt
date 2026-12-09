package dev.oscarsoria.ensayo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.oscarsoria.ensayo.domain.model.Instrument

// Una "pastilla" por instrumento; puedes marcar varias (voz + guitarra, por ejemplo).
// FlowRow coloca las que caben y pasa a la línea de abajo las que no.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InstrumentChips(
    selected: Set<Instrument>,
    onToggle: (Instrument) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Instrument.entries.forEach { instrument ->
            FilterChip(
                selected = instrument in selected,
                onClick = { onToggle(instrument) },
                label = { Text(instrument.label) }
            )
        }
    }
}
