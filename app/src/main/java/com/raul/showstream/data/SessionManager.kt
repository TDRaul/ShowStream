package com.raul.showstream.data

import android.content.Context

class SessionManager(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences("showstream_session", Context.MODE_PRIVATE)

    fun isLoggedIn(): Boolean {
        return preferences.getBoolean("is_logged_in", false)
    }

    fun saveSession() {
        // Guardo que el servicio ha confirmado el inicio de sesión.
        preferences.edit()
            .putBoolean("is_logged_in", true)
            .apply()
    }

    fun clearSession() {
        // Borro la sesión cuando el usuario cierra su cuenta.
        preferences.edit()
            .clear()
            .apply()
    }
}