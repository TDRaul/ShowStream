package com.raul.showstream.data

// Estos son los datos que envío al servicio para iniciar sesión.
data class LoginRequest(
    val email: String,
    val password: String
)