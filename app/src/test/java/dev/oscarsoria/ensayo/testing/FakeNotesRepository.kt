package dev.oscarsoria.ensayo.testing

import dev.oscarsoria.ensayo.domain.model.SetlistNote
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.NotesRepository

// El tablón del "servidor", en memoria: notas por setlist, la más nueva primero
class FakeNotesRepository : NotesRepository {
    val notesBySetlist = mutableMapOf<String, MutableList<SetlistNote>>()

    // Si no es null, la próxima llamada falla con este mensaje
    var nextError: String? = null
    var loads = 0
        private set
    private var nextId = 1

    override suspend fun notes(setlistId: String): ApiResult<List<SetlistNote>> {
        // Cuenta también las veces que falla
        loads++
        return result { notesBySetlist[setlistId].orEmpty().toList() }
    }

    override suspend fun add(setlistId: String, text: String): ApiResult<SetlistNote> = result {
        val note = SetlistNote(
            id = "n-${nextId++}",
            text = text.trim(),
            createdAt = 1_000L,
            authorName = "Yo",
            canDelete = true
        )
        notesBySetlist.getOrPut(setlistId) { mutableListOf() }.add(0, note)
        note
    }

    override suspend fun delete(setlistId: String, noteId: String): ApiResult<Unit> = result {
        notesBySetlist[setlistId]?.removeAll { it.id == noteId }
        Unit
    }

    private inline fun <T> result(block: () -> T): ApiResult<T> {
        nextError?.let {
            nextError = null
            return ApiResult.Failure(it)
        }
        return ApiResult.Success(block())
    }
}
