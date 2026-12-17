package com.raul.showstream.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.raul.showstream.data.SeriesRepository
import com.raul.showstream.data.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SeriesViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = SeriesRepository(application)
    private val sessionManager = SessionManager(application)

    private val _uiState = MutableStateFlow(SeriesUiState())
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        if (
            _uiState.value.isLoading ||
            _uiState.value.isLoggingOut ||
            _uiState.value.loggedOut
        ) {
            return
        }

        _uiState.update {
            it.copy(isLoading = true, errorMessage = null)
        }

        loadJob = viewModelScope.launch {
            try {
                // Muestro primero las series que ya están guardadas.
                val savedSeries = repository.observeSeries().first()
                _uiState.update { it.copy(series = savedSeries) }

                // Intento actualizar el catálogo desde Internet.
                repository.refreshSeries()

                val updatedSeries = repository.observeSeries().first()
                _uiState.update {
                    it.copy(
                        series = updatedSeries,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Conservo la lista local cuando falla la actualización.
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage =
                            "No se ha podido actualizar. Revisa tu conexión y reintenta."
                    )
                }
            }
        }
    }

    fun logout() {
        if (_uiState.value.isLoggingOut || _uiState.value.loggedOut) {
            return
        }

        _uiState.update { it.copy(isLoggingOut = true) }

        viewModelScope.launch {
            try {
                // Detengo la descarga antes de borrar los datos.
                loadJob?.cancelAndJoin()

                repository.clearSeries()
                sessionManager.clearSession()

                _uiState.value = SeriesUiState(loggedOut = true)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoggingOut = false,
                        errorMessage =
                            "No se han podido borrar los datos. Intenta cerrar sesión otra vez."
                    )
                }
            }
        }
    }
}