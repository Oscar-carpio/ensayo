package dev.oscarsoria.ensayo.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import dev.oscarsoria.ensayo.R
import dev.oscarsoria.ensayo.domain.model.Avatar

// Cada avatar = un icono blanco sobre un círculo de color.
// Colores oscuros a propósito: el icono blanco se ve bien en modo claro y en oscuro
@DrawableRes
fun Avatar.iconRes(): Int = when (this) {
    Avatar.MICRO -> R.drawable.ic_mic
    Avatar.AURICULARES -> R.drawable.ic_headphones
    Avatar.NOTA -> R.drawable.ic_music_note
    Avatar.PIANO -> R.drawable.ic_piano
    Avatar.ALTAVOZ -> R.drawable.ic_speaker
    Avatar.DISCO -> R.drawable.ic_album
    Avatar.ONDAS -> R.drawable.ic_graphic_eq
    Avatar.ESTRELLA -> R.drawable.ic_star
    Avatar.CORAZON -> R.drawable.ic_favorite
    Avatar.FUEGO -> R.drawable.ic_whatshot
    Avatar.RAYO -> R.drawable.ic_bolt
    Avatar.LUNA -> R.drawable.ic_dark_mode
}

fun Avatar.color(): Color = when (this) {
    Avatar.MICRO -> Color(0xFF4338CA) // índigo (el de la app)
    Avatar.AURICULARES -> Color(0xFF0F766E) // verde azulado
    Avatar.NOTA -> Color(0xFFB45309) // ámbar
    Avatar.PIANO -> Color(0xFF475569) // pizarra
    Avatar.ALTAVOZ -> Color(0xFF7C3AED) // violeta
    Avatar.DISCO -> Color(0xFF0369A1) // azul cielo
    Avatar.ONDAS -> Color(0xFF047857) // esmeralda
    Avatar.ESTRELLA -> Color(0xFFA16207) // dorado
    Avatar.CORAZON -> Color(0xFFBE123C) // rosa
    Avatar.FUEGO -> Color(0xFFC2410C) // naranja
    Avatar.RAYO -> Color(0xFF4D7C0F) // lima
    Avatar.LUNA -> Color(0xFF1E3A8A) // azul noche
}

// Los colores para las iniciales: los mismos que los avatares, en el mismo orden
val InitialsColors: List<Color> = Avatar.entries.map { it.color() }
