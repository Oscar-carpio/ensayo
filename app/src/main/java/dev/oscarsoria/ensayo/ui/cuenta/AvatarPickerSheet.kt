package dev.oscarsoria.ensayo.ui.cuenta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.oscarsoria.ensayo.domain.model.Avatar
import dev.oscarsoria.ensayo.ui.components.UserAvatar

// Hoja que sube desde abajo con todos los avatares. La primera opción son tus iniciales
// (= sin avatar). Al tocar uno se elige y la hoja se cierra; falta pulsar "Guardar perfil".
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AvatarPickerSheet(
    selected: Avatar?,
    displayName: String,
    onSelect: (Avatar?) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 32.dp)) {
            Text("Elige tu avatar", style = MaterialTheme.typography.titleLarge)
            Text(
                "Lo verán los músicos con los que compartas setlists.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // null = iniciales
                (listOf<Avatar?>(null) + Avatar.entries).forEach { avatar ->
                    AvatarOption(
                        avatar = avatar,
                        displayName = displayName,
                        isSelected = avatar == selected,
                        onClick = { onSelect(avatar) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarOption(
    avatar: Avatar?,
    displayName: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // El elegido lleva un anillo del color principal alrededor
    val ring = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        UserAvatar(
            avatar = avatar,
            name = displayName,
            size = 56.dp,
            modifier = Modifier
                .border(BorderStroke(3.dp, ring), CircleShape)
                .padding(4.dp)
        )
        Text(
            avatar?.label ?: "Iniciales",
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
