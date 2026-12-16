package com.raul.showstream.presentation

// Estos valores indican cómo va la petición de inicio de sesión.
data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Boolean = false
)