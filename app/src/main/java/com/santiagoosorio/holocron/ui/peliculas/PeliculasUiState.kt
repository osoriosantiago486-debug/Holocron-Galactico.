package com.santiagoosorio.holocron.ui.peliculas

import com.santiagoosorio.holocron.data.model.Pelicula

sealed interface PeliculasUiState {
    object Loading : PeliculasUiState
    data class Success(val peliculas: List<Pelicula>) : PeliculasUiState
    data class Error(val mensaje: String) : PeliculasUiState
}
