package com.santiagoosorio.holocron.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.santiagoosorio.holocron.data.repository.StarWarsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetalleViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var currentPersonajeId: String? = null
    private var estaCargando = false

    fun cargarDetalle(id: String) {
        // Prevent duplicate network calls on device configuration change / rotation
        if (currentPersonajeId == id && (_uiState.value is DetalleUiState.Success || estaCargando)) {
            return
        }

        currentPersonajeId = id
        estaCargando = true
        _uiState.value = DetalleUiState.Loading

        viewModelScope.launch {
            val result = repository.obtenerDetalle(id)
            estaCargando = false

            result.fold(
                onSuccess = { detalle ->
                    _uiState.value = DetalleUiState.Success(detalle)
                },
                onFailure = { error ->
                    _uiState.value = DetalleUiState.Error(
                        error.localizedMessage ?: "Error al obtener el detalle del personaje. Verifica tu conexión."
                    )
                }
            )
        }
    }

    fun reintentar() {
        currentPersonajeId?.let { id ->
            currentPersonajeId = null // Force reload
            cargarDetalle(id)
        }
    }

    class Factory(
        private val repository: StarWarsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DetalleViewModel::class.java)) {
                return DetalleViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
