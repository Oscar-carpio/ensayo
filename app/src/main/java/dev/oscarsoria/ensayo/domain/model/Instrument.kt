package dev.oscarsoria.ensayo.domain.model

// Los mismos nombres que en el servidor: viajan como texto ("GUITARRA")
enum class Instrument(val label: String) {
    VOZ("Voz"),
    GUITARRA("Guitarra"),
    BAJO("Bajo"),
    BATERIA("Batería"),
    TECLADO("Teclado"),
    OTRO("Otro")
}

// "Voz · Guitarra", siempre en el orden del enum
fun Set<Instrument>.labels(): String =
    Instrument.entries.filter { it in this }.joinToString(" · ") { it.label }
