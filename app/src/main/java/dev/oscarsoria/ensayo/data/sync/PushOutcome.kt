package dev.oscarsoria.ensayo.data.sync

import retrofit2.HttpException

// Lleva la cuenta de lo que se sube y de lo que el servidor rechaza.
// Un dato rechazado NO corta la sincronización: se apunta y se sigue con el siguiente.
class PushOutcome {
    var uploaded = 0
        private set

    private val rejectedNames = mutableListOf<String>()
    val rejected: List<String> get() = rejectedNames

    suspend fun tryUpload(name: String, upload: suspend () -> Unit) {
        try {
            upload()
            uploaded++
        } catch (e: HttpException) {
            // Se queda pendiente en el móvil: no se pierde nada
            if (isRejectedItem(e.code())) rejectedNames += name else throw e
        }
    }
}
