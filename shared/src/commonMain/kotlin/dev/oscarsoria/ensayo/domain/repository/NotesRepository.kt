package dev.oscarsoria.ensayo.domain.repository

import dev.oscarsoria.ensayo.domain.model.SetlistNote

// El tablón de notas de un setlist. Siempre online: las notas viven en el servidor
// para que todo el grupo vea lo mismo
interface NotesRepository {
    // De la más nueva a la más vieja
    suspend fun notes(setlistId: String): ApiResult<List<SetlistNote>>

    // Devuelve la nota ya guardada (con su id, autor y fecha del servidor)
    suspend fun add(setlistId: String, text: String): ApiResult<SetlistNote>

    suspend fun delete(setlistId: String, noteId: String): ApiResult<Unit>

    companion object {
        // El mismo límite que el servidor (NoteRequest.MAX_LENGTH)
        const val MAX_LENGTH = 1000
    }
}
