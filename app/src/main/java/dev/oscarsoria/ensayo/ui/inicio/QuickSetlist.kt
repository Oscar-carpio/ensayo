package dev.oscarsoria.ensayo.ui.inicio

import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SharedSetlist
import java.text.Collator
import java.util.Locale

// Una tarjeta de "Acceso rápido" en Inicio: puede ser un setlist mío o uno compartido
data class QuickSetlist(
    val id: String,
    val name: String,
    val date: Long?,
    // null = es mío; si no, el nombre de quien me lo compartió
    val ownerName: String? = null
) {
    val isShared: Boolean get() = ownerName != null
}

object QuickSetlists {
    // Orden de diccionario español, igual que en el buscador de canciones
    private val spanish: Collator = Collator.getInstance(Locale.forLanguageTag("es")).apply {
        strength = Collator.PRIMARY
    }

    /**
     * Junta mis setlists y los compartidos que tengan estrella.
     * Si borras un setlist (o te quitan de uno), su id sigue en DataStore,
     * pero aquí ya no aparece porque no está en ninguna de las dos listas.
     */
    fun build(
        own: List<Setlist>,
        shared: List<SharedSetlist>,
        favoriteIds: Set<String>
    ): List<QuickSetlist> {
        if (favoriteIds.isEmpty()) return emptyList()
        val mine = own.filter { it.id in favoriteIds }
            .map { QuickSetlist(id = it.id, name = it.name, date = it.date) }
        val fromOthers = shared.filter { it.id in favoriteIds }
            .map { QuickSetlist(it.id, it.name, it.date, ownerName = it.ownerName) }
        return (mine + fromOthers).sortedWith(compareBy(spanish) { it.name })
    }
}
