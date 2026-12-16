package dev.oscarsoria.ensayo.data.sync

import dev.oscarsoria.ensayo.domain.repository.SyncResult

// Qué hacer cuando termina una sincronización en segundo plano
enum class SyncDecision { DONE, RETRY, GIVE_UP }

// Como mucho 5 reintentos seguidos; después se espera a la siguiente periódica
const val MAX_SYNC_ATTEMPTS = 5

// attempt empieza en 0 (primer intento)
fun decideSync(result: SyncResult, attempt: Int): SyncDecision = when (result) {
    is SyncResult.Success -> SyncDecision.DONE
    is SyncResult.Failure ->
        if (result.canRetry && attempt < MAX_SYNC_ATTEMPTS) {
            SyncDecision.RETRY
        } else {
            SyncDecision.GIVE_UP
        }
}

// 5xx = fallo del servidor; 408 y 429 = "espera un poco y vuelve a probar"
fun isRetryable(httpCode: Int): Boolean = httpCode >= 500 || httpCode == 408 || httpCode == 429

// Guía 31: el servidor rechaza ESE dato concreto (no es tuyo, no es válido...).
// Se apunta y se sigue con el resto. 401 (sesión) y 5xx (servidor) cortan la sync entera.
fun isRejectedItem(httpCode: Int): Boolean =
    httpCode in 400..499 && httpCode != 401 && !isRetryable(httpCode)
