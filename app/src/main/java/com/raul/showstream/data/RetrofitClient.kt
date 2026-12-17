package com.raul.showstream.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val authRetrofit = Retrofit.Builder()
        .baseUrl("https://authfunction-vqjksimkta-ew.a.run.app/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApi = authRetrofit.create(AuthApi::class.java)

    // Uso otro cliente porque las series están en un servicio diferente.
    private val seriesRetrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val seriesApi: TvMazeApi = seriesRetrofit.create(TvMazeApi::class.java)
}