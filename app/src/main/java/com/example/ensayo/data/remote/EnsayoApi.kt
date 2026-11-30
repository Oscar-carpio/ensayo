package com.example.ensayo.data.remote

import com.example.ensayo.data.remote.dto.CredentialsDto
import com.example.ensayo.data.remote.dto.TokenDto
import retrofit2.http.Body
import retrofit2.http.POST

interface EnsayoApi {
    @POST("api/auth/register")
    suspend fun register(@Body body: CredentialsDto): TokenDto

    @POST("api/auth/login")
    suspend fun login(@Body body: CredentialsDto): TokenDto
}
