package dev.oscarsoria.ensayo.data.share

import android.net.Uri
import dev.oscarsoria.ensayo.domain.repository.SetlistRepository
import dev.oscarsoria.ensayo.domain.repository.SongRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

// Junta las piezas: repositorios + codec (puro) + archivos (FileStore)
class SetlistTransfer @Inject constructor(
    private val setlists: SetlistRepository,
    private val songs: SongRepository,
    private val store: SetlistFileStore
) {
    // Devuelve la Uri del archivo listo para compartir, o null si el setlist no existe
    suspend fun export(setlistId: String): Uri? {
        val setlist = setlists.observeSetlist(setlistId).first() ?: return null
        val items = setlists.observeItems(setlistId).first()
        val file = SetlistFileCodec.create(setlist, items, now = System.currentTimeMillis())
        return store.writeToCache(
            SetlistFileCodec.fileName(setlist.name),
            SetlistFileCodec.encode(file)
        )
    }

    // Lanza InvalidSetlistFileException con un mensaje para el usuario si algo no cuadra
    suspend fun importFile(uri: Uri): ImportResult {
        val file = SetlistFileCodec.decode(store.readText(uri))
        val existingSongIds = songs.observeSongs().first().map { it.id }.toSet()
        val setlistExists = setlists.observeSetlist(file.setlist.id).first() != null
        val plan = SetlistFileCodec.planImport(
            file,
            existingSongIds = existingSongIds,
            setlistExists = setlistExists,
            now = System.currentTimeMillis()
        )
        // Primero las canciones, luego el setlist y al final las relaciones,
        // porque setlist_songs apunta a las dos tablas
        plan.newSongs.forEach { songs.save(it) }
        setlists.save(plan.setlist)
        plan.items.forEach { setlists.addSong(plan.setlist.id, it.songId, it.semitones) }
        return ImportResult(
            setlistName = plan.setlist.name,
            newSongs = plan.newSongs.size,
            existingSongs = plan.existingSongCount
        )
    }
}
