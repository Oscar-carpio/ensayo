package dev.oscarsoria.ensayo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.oscarsoria.ensayo.domain.model.Avatar
import dev.oscarsoria.ensayo.domain.model.Initials

// El círculo de un usuario: su avatar si lo eligió, si no sus iniciales.
// size: 40 dp en listas, 72 dp en Cuenta, 96 dp en la ficha del músico
@Composable
fun UserAvatar(avatar: Avatar?, name: String, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val background = avatar?.color()
        ?: InitialsColors[Initials.colorIndex(name, InitialsColors.size)]
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
    ) {
        if (avatar != null) {
            Icon(
                painter = painterResource(avatar.iconRes()),
                // El nombre ya está escrito al lado: TalkBack no tiene que leer "micro"
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * ICON_FRACTION)
            )
        } else {
            Text(
                text = Initials.of(name),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * TEXT_FRACTION).sp
            )
        }
    }
}

// Proporciones respecto al círculo: así se ve bien en cualquier tamaño
private const val ICON_FRACTION = 0.55f
private const val TEXT_FRACTION = 0.4f
