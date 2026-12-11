package dev.oscarsoria.ensayo.ui.cancion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.oscarsoria.ensayo.domain.util.EventDates

/**
 * Hoja de abajo con una casilla por setlist. Las que ya tienen la canción salen marcadas:
 * si marcas, se añade; si desmarcas, se quita. Nada cambia hasta pulsar «Guardar».
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetlistPickerSheet(
    songTitle: String,
    choices: List<SetlistChoice>,
    onSave: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    // Estado solo de la hoja: se crea al abrirla con lo que hay ahora en Room
    var selected by remember {
        mutableStateOf(choices.filter { it.containsSong }.map { it.setlist.id }.toSet())
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            "Añadir «$songTitle» a…",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        if (choices.isEmpty()) {
            Text(
                "Todavía no tienes setlists. Crea uno en la pestaña Setlists.",
                modifier = Modifier.padding(24.dp)
            )
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                items(choices, key = { it.setlist.id }) { choice ->
                    val id = choice.setlist.id
                    val checked = id in selected
                    val toggle = { selected = if (checked) selected - id else selected + id }
                    ListItem(
                        leadingContent = {
                            Checkbox(checked = checked, onCheckedChange = { toggle() })
                        },
                        headlineContent = { Text(choice.setlist.name) },
                        supportingContent = {
                            choice.setlist.date?.let { Text(EventDates.format(it)) }
                        },
                        modifier = Modifier.clickable { toggle() }
                    )
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
            Button(
                onClick = {
                    onSave(selected)
                    onDismiss()
                },
                enabled = choices.isNotEmpty()
            ) { Text("Guardar") }
        }
    }
}
