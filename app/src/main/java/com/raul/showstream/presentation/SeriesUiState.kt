package com.raul.showstream.presentation

import com.raul.showstream.data.SeriesEntity

data class SeriesUiState(
    val series: List<SeriesEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggingOut: Boolean = false,
    val loggedOut: Boolean = false
)