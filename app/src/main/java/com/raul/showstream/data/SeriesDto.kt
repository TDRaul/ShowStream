package com.raul.showstream.data

data class SeriesDto(
    val id: Int,
    val name: String?,
    val image: SeriesImageDto?,
    val summary: String?,
    val genres: List<String>?,
    val premiered: String?,
    val status: String?,
    val language: String?,
    val rating: SeriesRatingDto?,
    val officialSite: String?
)

data class SeriesImageDto(
    val medium: String?,
    val original: String?
)

data class SeriesRatingDto(
    val average: Double?
)