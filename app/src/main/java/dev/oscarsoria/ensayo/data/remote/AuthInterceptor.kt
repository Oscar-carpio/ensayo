package dev.oscarsoria.ensayo.data.remote

import dev.oscarsoria.ensayo.data.session.TokenStore
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor @Inject constructor(private val tokenStore: TokenStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // OkHttp llama a esto en un hilo de red, nunca en el principal: aquí runBlocking es seguro
        val token = runBlocking { tokenStore.currentToken() }
        val request = if (token == null) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}
