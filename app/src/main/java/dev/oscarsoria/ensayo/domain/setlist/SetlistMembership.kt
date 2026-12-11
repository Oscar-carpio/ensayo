package dev.oscarsoria.ensayo.domain.setlist

/**
 * Qué hay que hacer al pulsar «Guardar» en «Añadir a setlist…».
 * current = donde ya estaba la canción; selected = las casillas marcadas ahora.
 */
data class MembershipChange(val toAdd: Set<String>, val toRemove: Set<String>) {
    val isEmpty: Boolean get() = toAdd.isEmpty() && toRemove.isEmpty()
}

object SetlistMembership {
    fun plan(current: Set<String>, selected: Set<String>): MembershipChange =
        MembershipChange(toAdd = selected - current, toRemove = current - selected)

    // El texto del aviso: "Añadida a 2 setlists · Quitada de 1"
    fun summary(change: MembershipChange): String? {
        if (change.isEmpty) return null
        val parts = buildList {
            if (change.toAdd.isNotEmpty()) add("Añadida a ${count(change.toAdd.size)}")
            if (change.toRemove.isNotEmpty()) add("Quitada de ${count(change.toRemove.size)}")
        }
        return parts.joinToString(" · ")
    }

    private fun count(n: Int) = if (n == 1) "1 setlist" else "$n setlists"
}
