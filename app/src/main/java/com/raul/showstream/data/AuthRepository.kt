package com.raul.showstream.data

import com.raul.showstream.BuildConfig
import retrofit2.Response

class AuthRepository {

    suspend fun login(
        email: String,
        password: String
    ): Response<LoginResponse> {
        // Preparo los datos para iniciar sesión.
        val request = LoginRequest(
            email = email,
            password = password
        )

        return RetrofitClient.authApi.login(
            apiKey = BuildConfig.AUTH_API_KEY,
            request = request
        )
    }

    suspend fun register(
        email: String,
        password: String
    ): Response<LoginResponse> {
        // Preparo los datos para crear una cuenta.
        val request = LoginRequest(
            email = email,
            password = password
        )

        return RetrofitClient.authApi.register(
            apiKey = BuildConfig.AUTH_API_KEY,
            request = request
        )
    }
}