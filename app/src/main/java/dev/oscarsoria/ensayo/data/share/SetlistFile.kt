package dev.oscarsoria.ensayo.data.share

import kotlinx.serialization.Serializable

// Lo que va dentro del archivo .json. Es nuestro "formato de intercambio":
// si algún día cambia, subimos VERSION y la app sabe qué está leyendo.
@Serializable
data class SetlistFile(
    val format: String = FORMAT,
    val version: Int = VERSION,
    val exportedAt: Long,
    val setlist: SetlistDto,
    val songs: List<SongDto>,
    // En el orden del setlist
    val items: List<ItemDto>
) {
    companion object {
        const val FORMAT = "ensayo-setlist"
        const val VERSION = 1
    }
}

@Serializable
data class SetlistDto(val id: String, val name: String, val date: Long? = null)

@Serializable
data class SongDto(
    val id: String,
    val title: String,
    val artist: String = "",
    val musicalKey: String,
    val bpm: Int? = null,
    val content: String
)

@Serializable
data class ItemDto(val songId: String, val semitones: Int = 0)
