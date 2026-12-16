package com.raul.showstream.presentation

import androidx.lifecycle.viewModelScope
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.raul.showstream.data.SessionManager
import com.google.gson.JsonParseException
import com.raul.showstream.data.AuthRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository()
    private val sessionManager = SessionManager(application)

    // Solo modifico el estado desde este ViewModel.
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        // Evito enviar otra petición mientras hay una en marcha.
        if (_uiState.value.isLoading || _uiState.value.loginSuccess) {
            return
        }

        _uiState.value = LoginUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val response = repository.login(email, password)
                val body = response.body()

                if (
                    response.isSuccessful &&
                    body?.ok == true &&
                    !body.token.isNullOrBlank()
                ) {
                    // Guardo la sesión después de recibir una respuesta válida.
                    sessionManager.saveSession()
                    _uiState.value = LoginUiState(loginSuccess = true)
                } else {
                    val message = when (response.code()) {
                        401 -> "Email o contraseña incorrectos."
                        403 -> "No se ha podido autorizar el acceso al servicio."
                        429 -> "Demasiados intentos. Espera un momento."
                        in 500..599 -> "El servicio no está disponible. Inténtalo más tarde."
                        else -> "No se ha podido iniciar sesión. Inténtalo de nuevo."
                    }

                    _uiState.value = LoginUiState(errorMessage = message)
                }
            } catch (exception: IOException) {
                _uiState.value = LoginUiState(
                    errorMessage = "No se ha podido conectar. Revisa tu conexión."
                )
            } catch (exception: JsonParseException) {
                _uiState.value = LoginUiState(
                    errorMessage = "La respuesta del servicio no se ha podido leer."
                )
            }
        }
    }

    fun clearError() {
        // Quito el mensaje después de mostrarlo en la pantalla.
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}