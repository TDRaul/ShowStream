package com.raul.showstream.data

import retrofit2.http.GET

interface TvMazeApi {

    // Descargo el catálogo desde el endpoint que pide la práctica.
    @GET("shows")
    suspend fun getSeries(): List<SeriesDto>
}