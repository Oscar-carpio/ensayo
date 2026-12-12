package dev.oscarsoria.ensayo.data.notes

import dev.oscarsoria.ensayo.data.remote.EnsayoApi
import dev.oscarsoria.ensayo.data.remote.apiCall
import dev.oscarsoria.ensayo.data.remote.defaultHttpMessage
import dev.oscarsoria.ensayo.data.remote.dto.NoteDto
import dev.oscarsoria.ensayo.data.remote.dto.NoteRequestDto
import dev.oscarsoria.ensayo.domain.model.Avatar
import dev.oscarsoria.ensayo.domain.model.SetlistNote
import dev.oscarsoria.ensayo.domain.repository.ApiResult
import dev.oscarsoria.ensayo.domain.repository.NotesRepository
import javax.inject.Inject
import retrofit2.HttpException

class RemoteNotesRepository @Inject constructor(private val api: EnsayoApi) : NotesRepository {

    override suspend fun notes(setlistId: String): ApiResult<List<SetlistNote>> =
        apiCall(::notesErrorMessage) { api.notes(setlistId).map { it.toNote() } }

    override suspend fun add(setlistId: String, text: String): ApiResult<SetlistNote> =
        apiCall(::notesErrorMessage) {
            api.addNote(setlistId, NoteRequestDto(text.trim())).toNote()
        }

    override suspend fun delete(setlistId: String, noteId: String): ApiResult<Unit> =
        apiCall(::notesErrorMessage) {
            val response = api.deleteNote(setlistId, noteId)
            if (!response.isSuccessful) throw HttpException(response)
        }
}

internal fun NoteDto.toNote() = SetlistNote(
    id = id,
    text = text,
    createdAt = createdAt,
    authorName = authorName,
    canDelete = canDelete,
    authorAvatar = Avatar.fromKey(authorAvatar)
)

internal fun notesErrorMessage(code: Int): String = when (code) {
    404 -> NOT_FOUND_MESSAGE
    400 -> "La nota está vacía o es demasiado larga (máximo 1000 caracteres)."
    else -> defaultHttpMessage(code)
}

private const val NOT_FOUND_MESSAGE =
    "No puedes ver las notas de este setlist. Si es tuyo, sincroniza en Cuenta; " +
        "si te lo compartieron, puede que ya no tengas acceso."
