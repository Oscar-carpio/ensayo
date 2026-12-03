package dev.oscarsoria.ensayo.ui.herramientas

import androidx.annotation.DrawableRes
import dev.oscarsoria.ensayo.R

// Las herramientas de la pestaña. Para añadir una nueva: una línea aquí
// y su pantalla en EnsayoNavHost. available = false la muestra como "Próximamente".
enum class Herramienta(
    val title: String,
    val description: String,
    @param:DrawableRes val icon: Int,
    val available: Boolean
) {
    ACORDES_GUITARRA(
        title = "Acordes de guitarra",
        description = "Diagramas con trastes y dedos",
        icon = R.drawable.ic_grid_view,
        available = true
    ),
    ACORDES_PIANO(
        title = "Acordes de piano",
        description = "Las notas de cada acorde en el teclado",
        icon = R.drawable.ic_piano,
        available = false
    ),
    AFINADOR(
        title = "Afinador",
        description = "Guitarra, bajo y ukelele con el micrófono",
        icon = R.drawable.ic_tune,
        available = false
    )
}
