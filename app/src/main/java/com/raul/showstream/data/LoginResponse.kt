package com.raul.showstream.data

// Guardo la respuesta que devuelve el servicio de login.
data class LoginResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val token: String? = null,
    val error: String? = null
)