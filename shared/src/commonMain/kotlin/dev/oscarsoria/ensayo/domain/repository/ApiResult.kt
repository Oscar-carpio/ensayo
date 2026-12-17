package dev.oscarsoria.ensayo.domain.repository

// Resultado de hablar con el servidor: o el valor, o un mensaje para enseñar al usuario
sealed interface ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>

    data class Failure(val message: String) : ApiResult<Nothing>
}
