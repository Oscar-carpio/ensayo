package dev.oscarsoria.ensayo.data.share

import dev.oscarsoria.ensayo.domain.model.Setlist
import dev.oscarsoria.ensayo.domain.model.SetlistItem
import dev.oscarsoria.ensayo.domain.model.Song
import java.text.Normalizer
import java.util.UUID
import kotlinx.serialization.json.Json

// Error con un mensaje que se puede enseñar tal cual al usuario
class InvalidSetlistFileException(message: String) : Exception(message)

// Lo que hay que guardar al importar (se calcula sin tocar la base de datos)
data class ImportPlan(
    val setlist: Setlist,
    val newSongs: List<Song>,
    val existingSongCount: Int,
    val items: List<ItemDto>
)

data class ImportResult(val setlistName: String, val newSongs: Int, val existingSongs: Int)

// Todo puro: sin Android, sin base de datos. Por eso se puede testear fácil.
object SetlistFileCodec {
    // Un setlist con 50 canciones ocupa unos 100 KB; 2 MB es más que suficiente
    const val MAX_CHARS = 2_000_000

    private val json = Json {
        prettyPrint = true // legible si alguien abre el archivo
        ignoreUnknownKeys = true // una versión futura puede añadir campos
        encodeDefaults = true // para que se escriban format y version
    }

    fun create(setlist: Setlist, items: List<SetlistItem>, now: Long): SetlistFile {
        val ordered = items.sortedBy { it.position }
        return SetlistFile(
            exportedAt = now,
            setlist = SetlistDto(setlist.id, setlist.name, setlist.date),
            songs = ordered.map { it.song.toDto() }.distinctBy { it.id },
            items = ordered.map { ItemDto(it.song.id, it.semitones) }
        )
    }

    fun encode(file: SetlistFile): String = json.encodeToString(SetlistFile.serializer(), file)

    fun decode(text: String): SetlistFile {
        if (text.length > MAX_CHARS) {
            throw InvalidSetlistFileException("El archivo es demasiado grande.")
        }
        val file = try {
            json.decodeFromString(SetlistFile.serializer(), text)
        } catch (e: IllegalArgumentException) {
            // SerializationException hereda de IllegalArgumentException
            throw InvalidSetlistFileException("Este archivo no es un setlist de Ensayo.")
        }
        if (file.format != SetlistFile.FORMAT) {
            throw InvalidSetlistFileException("Este archivo no es un setlist de Ensayo.")
        }
        if (file.version > SetlistFile.VERSION) {
            throw InvalidSetlistFileException(
                "Este setlist viene de una versión más nueva de Ensayo. Actualiza la app."
            )
        }
        return file
    }

    // "Concierto en la Plaza" -> "setlist-concierto-en-la-plaza.json"
    fun fileName(setlistName: String): String {
        val slug = Normalizer.normalize(setlistName, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .take(40)
            .trim('-')
        return "setlist-${slug.ifEmpty { "sin-nombre" }}.json"
    }

    // Reglas al importar:
    // - Canción que ya tienes (mismo id): NO se toca, por si la editaste.
    // - Setlist que ya tienes (mismo id): se crea una copia con id nuevo.
    // - Items que apuntan a canciones que no vienen en el archivo: se ignoran.
    fun planImport(
        file: SetlistFile,
        existingSongIds: Set<String>,
        setlistExists: Boolean,
        now: Long,
        newId: () -> String = { UUID.randomUUID().toString() }
    ): ImportPlan {
        val songIds = file.songs.map { it.id }.toSet()
        val setlist = Setlist(
            id = if (setlistExists) newId() else file.setlist.id,
            name = if (setlistExists) "${file.setlist.name} (copia)" else file.setlist.name,
            date = file.setlist.date,
            createdAt = now
        )
        return ImportPlan(
            setlist = setlist,
            newSongs = file.songs
                .distinctBy { it.id }
                .filterNot { it.id in existingSongIds }
                .map { it.toDomain(now) },
            existingSongCount = file.songs.distinctBy { it.id }.count { it.id in existingSongIds },
            items = file.items.filter { it.songId in songIds }.distinctBy { it.songId }
        )
    }

    fun summary(result: ImportResult): String {
        val total = result.newSongs + result.existingSongs
        val songs = if (total == 1) "1 canción" else "$total canciones"
        val base = "«${result.setlistName}» importado con $songs."
        return when (result.existingSongs) {
            0 -> base
            1 -> "$base 1 ya estaba en tu repertorio y no se ha duplicado."
            else ->
                "$base ${result.existingSongs} ya estaban en tu repertorio " +
                    "y no se han duplicado."
        }
    }
}

private fun Song.toDto() = SongDto(
    id = id,
    title = title,
    artist = artist,
    musicalKey = musicalKey,
    bpm = bpm,
    content = content
)

private fun SongDto.toDomain(now: Long) = Song(
    id = id,
    title = title,
    artist = artist,
    musicalKey = musicalKey,
    bpm = bpm,
    content = content,
    createdAt = now
)
