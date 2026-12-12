package dev.oscarsoria.ensayo.ui.musicos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.oscarsoria.ensayo.domain.model.Musician
import dev.oscarsoria.ensayo.domain.model.labels
import dev.oscarsoria.ensayo.ui.components.UserAvatar

// La "ficha" de un músico: sale al tocarlo en la lista
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicianProfileSheet(musician: Musician, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 40.dp)
        ) {
            UserAvatar(musician.avatar, musician.displayName, size = 96.dp)
            Text(musician.displayName, style = MaterialTheme.typography.headlineSmall)
            val instruments = musician.instruments.labels()
            if (instruments.isNotEmpty()) {
                Text(
                    instruments,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (musician.city.isNotBlank()) {
                Text(musician.city, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                musician.bio.ifBlank { "Todavía no ha escrito nada sobre sí mismo." },
                style = MaterialTheme.typography.bodyLarge,
                fontStyle = if (musician.bio.isBlank()) FontStyle.Italic else FontStyle.Normal,
                color = if (musician.bio.isBlank()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center
            )
            Text(
                musician.maskedEmail,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
