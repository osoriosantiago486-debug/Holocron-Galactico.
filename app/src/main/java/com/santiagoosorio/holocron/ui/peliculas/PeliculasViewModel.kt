package com.santiagoosorio.holocron.ui.peliculas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.santiagoosorio.holocron.data.repository.StarWarsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeliculasViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PeliculasUiState>(PeliculasUiState.Loading)
    val uiState: StateFlow<PeliculasUiState> = _uiState.asStateFlow()

    private var estaCargando = false

    init {
        cargarPeliculas()
    }

    fun cargarPeliculas() {
        if (estaCargando) return
        estaCargando = true
        _uiState.value = PeliculasUiState.Loading

        viewModelScope.launch {
            val result = repository.obtenerPeliculas()
            estaCargando = false

            result.fold(
                onSuccess = { peliculas ->
                    _uiState.value = PeliculasUiState.Success(peliculas)
                },
                onFailure = { error ->
                    _uiState.value = PeliculasUiState.Error(
                        error.localizedMessage ?: "Error al obtener películas. Verifica tu conexión."
                    )
                }
            )
        }
    }

    fun reintentar() {
        cargarPeliculas()
    }

    class Factory(
        private val repository: StarWarsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PeliculasViewModel::class.java)) {
                return PeliculasViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
