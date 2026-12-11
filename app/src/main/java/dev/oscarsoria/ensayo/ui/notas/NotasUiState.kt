package dev.oscarsoria.ensayo.ui.notas

import dev.oscarsoria.ensayo.domain.model.SetlistNote
import dev.oscarsoria.ensayo.domain.repository.NotesRepository

data class NotasUiState(
    val setlistName: String = "",
    val isLoading: Boolean = true,
    // Las notas viven en el servidor: sin cuenta no se pueden ver
    val needsLogin: Boolean = false,
    val notes: List<SetlistNote> = emptyList(),
    // Lo que estás escribiendo abajo
    val draft: String = "",
    val isSending: Boolean = false,
    val message: String? = null
) {
    val canSend: Boolean
        get() = draft.isNotBlank() && !isSending

    // Cuántas letras te quedan (el contador sale cuando quedan pocas)
    val remaining: Int
        get() = NotesRepository.MAX_LENGTH - draft.length
}
