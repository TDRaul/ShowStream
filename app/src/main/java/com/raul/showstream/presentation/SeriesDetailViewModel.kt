package com.raul.showstream.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.raul.showstream.data.SeriesEntity
import com.raul.showstream.data.SeriesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SeriesDetailUiState(
    val series: SeriesEntity? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class SeriesDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = SeriesRepository(application)

    private val _uiState = MutableStateFlow(SeriesDetailUiState())
    val uiState = _uiState.asStateFlow()

    init {
        // Recibo el identificador de la serie seleccionada en la lista.
        val seriesId = savedStateHandle.get<Int>("seriesId") ?: -1

        viewModelScope.launch {
            try {
                repository.observeSeriesById(seriesId).collect { series ->
                    _uiState.value = SeriesDetailUiState(
                        series = series,
                        isLoading = false,
                        errorMessage = if (series == null) {
                            "No se ha encontrado la serie."
                        } else {
                            null
                        }
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = SeriesDetailUiState(
                    isLoading = false,
                    errorMessage = "No se ha podido leer la información."
                )
            }
        }
    }
}