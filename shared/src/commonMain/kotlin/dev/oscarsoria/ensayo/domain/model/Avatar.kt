package dev.oscarsoria.ensayo.domain.model

// Los avatares que se pueden elegir. Los mismos nombres que en el servidor:
// viajan como texto ("MICRO"). El dibujo y el color los pone la app (ui/components/AvatarStyle.kt)
enum class Avatar(val label: String) {
    MICRO("Micro"),
    AURICULARES("Auriculares"),
    NOTA("Nota"),
    PIANO("Piano"),
    ALTAVOZ("Altavoz"),
    DISCO("Disco"),
    ONDAS("Ondas"),
    ESTRELLA("Estrella"),
    CORAZON("Corazón"),
    FUEGO("Fuego"),
    RAYO("Rayo"),
    LUNA("Luna");

    companion object {
        // "MICRO" -> MICRO. null, "" o un nombre que esta versión no conoce -> null
        // (la app enseña las iniciales en vez de romperse)
        fun fromKey(key: String?): Avatar? =
            entries.firstOrNull { it.name.equals(key?.trim(), ignoreCase = true) }
    }
}

// Para quien no ha elegido avatar: un círculo de color con sus iniciales
object Initials {

    // "Ana López" -> "AL", "carpio" -> "C", "" -> "?"
    fun of(name: String): String {
        val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return "?"
        return words.take(2).joinToString("") { it.first().uppercase() }
    }

    // El mismo nombre siempre da el mismo color (para que no cambie cada vez que abres la app).
    // mod() en vez de % porque hashCode() puede ser negativo (mod siempre da 0..colorCount-1)
    fun colorIndex(name: String, colorCount: Int): Int =
        name.trim().lowercase().hashCode().mod(colorCount)
}
