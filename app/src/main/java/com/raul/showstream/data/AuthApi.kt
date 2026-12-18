package com.raul.showstream.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    // Envío las credenciales para iniciar sesión.
    @POST("login")
    suspend fun login(
        @Header("X-Api-Key") apiKey: String,
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Envío el email y la contraseña para registrar una cuenta.
    @POST("register")
    suspend fun register(
        @Header("X-Api-Key") apiKey: String,
        @Body request: LoginRequest
    ): Response<LoginResponse>
}