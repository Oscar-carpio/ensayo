package dev.oscarsoria.ensayo.data.remote

import dev.oscarsoria.ensayo.domain.repository.ApiResult
import java.io.IOException
import retrofit2.HttpException

// Envuelve una llamada al servidor: si va bien, Success; si falla, un mensaje entendible.
// onHttpError permite que cada pantalla explique a su manera un 404 o un 400.
internal suspend fun <T> apiCall(
    onHttpError: (Int) -> String = ::defaultHttpMessage,
    block: suspend () -> T
): ApiResult<T> = try {
    ApiResult.Success(block())
} catch (e: HttpException) {
    ApiResult.Failure(onHttpError(e.code()))
} catch (e: IOException) {
    ApiResult.Failure("Sin conexión con el servidor. Inténtalo de nuevo.")
}

internal fun defaultHttpMessage(code: Int): String = when (code) {
    401 -> "Tu sesión ha caducado. Cierra sesión y vuelve a entrar."
    400 -> "El servidor rechazó los datos. Revísalos."
    else -> "Error del servidor ($code)"
}
