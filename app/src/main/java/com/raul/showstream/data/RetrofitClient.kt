package com.raul.showstream.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Configuro la dirección del servicio de login.
    private val authRetrofit = Retrofit.Builder()
        .baseUrl("https://authfunction-vqjksimkta-ew.a.run.app/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApi = authRetrofit.create(AuthApi::class.java)
}