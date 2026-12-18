package com.raul.showstream.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParseException
import com.raul.showstream.data.AuthRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registered: Boolean = false
)

class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState = _uiState.asStateFlow()

    fun register(email: String, password: String) {
        if (_uiState.value.isLoading || _uiState.value.registered) {
            return
        }

        _uiState.value = RegisterUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val response = repository.register(email, password)

                if (response.isSuccessful && response.body()?.ok == true) {
                    // El registro correcto permite volver al login.
                    _uiState.value = RegisterUiState(registered = true)
                } else {
                    val message = when (response.code()) {
                        400 -> "Revisa el email y la contraseña."
                        409 -> "Este email ya está registrado."
                        401, 403 -> "No se ha podido autorizar el registro."
                        429 -> "Demasiados intentos. Espera un momento."
                        else -> "No se ha podido registrar la cuenta. Reintenta."
                    }

                    _uiState.value = RegisterUiState(
                        errorMessage = message
                    )
                }
            } catch (_: IOException) {
                _uiState.value = RegisterUiState(
                    errorMessage = "No se ha podido conectar. Revisa tu conexión."
                )
            } catch (_: JsonParseException) {
                _uiState.value = RegisterUiState(
                    errorMessage = "No se ha podido leer la respuesta."
                )
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}