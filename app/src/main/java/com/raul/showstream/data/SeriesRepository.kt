package com.raul.showstream.data

import android.content.Context
import androidx.core.text.HtmlCompat
import kotlinx.coroutines.flow.Flow

class SeriesRepository(context: Context) {

    private val dao = ShowStreamDatabase
        .getDatabase(context)
        .seriesDao()

    fun observeSeries(): Flow<List<SeriesEntity>> {
        return dao.observeSeries()
    }

    fun observeSeriesById(id: Int): Flow<SeriesEntity?> {
        return dao.observeSeriesById(id)
    }

    suspend fun refreshSeries() {
        // Primero descargo los datos. Si falla, conservo el catálogo local.
        val downloadedSeries = RetrofitClient.seriesApi.getSeries()

        val localSeries = downloadedSeries.map { series ->
            SeriesEntity(
                id = series.id,
                name = series.name ?: "Nombre no disponible",
                imageUrl = series.image?.medium ?: series.image?.original,
                summary = cleanSummary(series.summary),
                genres = series.genres
                    ?.joinToString(", ")
                    ?.ifBlank { "Géneros no disponibles" }
                    ?: "Géneros no disponibles",
                premiered = series.premiered,
                status = series.status,
                language = series.language,
                rating = series.rating?.average,
                officialSite = series.officialSite
            )
        }

        // Guardo el catálogo para poder consultarlo sin conexión.
        dao.replaceSeries(localSeries)
    }

    suspend fun clearSeries() {
        dao.clearSeries()
    }

    private fun cleanSummary(summary: String?): String {
        if (summary.isNullOrBlank()) {
            return "Resumen no disponible"
        }

        return HtmlCompat.fromHtml(
            summary,
            HtmlCompat.FROM_HTML_MODE_LEGACY
        ).toString().trim().ifBlank {
            "Resumen no disponible"
        }
    }
}