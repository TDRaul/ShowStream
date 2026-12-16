package com.raul.showstream.data

import com.raul.showstream.BuildConfig
import retrofit2.Response

class AuthRepository {

    suspend fun login(
        email: String,
        password: String
    ): Response<LoginResponse> {
        // Preparo los datos que necesita el servicio.
        val request = LoginRequest(
            email = email,
            password = password
        )

        // Uso la clave que Gradle obtiene de local.properties.
        return RetrofitClient.authApi.login(
            apiKey = BuildConfig.AUTH_API_KEY,
            request = request
        )
    }
}