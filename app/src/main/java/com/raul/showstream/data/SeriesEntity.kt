package com.raul.showstream.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "series")
data class SeriesEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val summary: String,
    val genres: String,
    val premiered: String?,
    val status: String?,
    val language: String?,
    val rating: Double?,
    val officialSite: String?
)