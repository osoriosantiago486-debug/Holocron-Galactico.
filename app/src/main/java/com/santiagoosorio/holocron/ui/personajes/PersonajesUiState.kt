package com.santiagoosorio.holocron.ui.personajes

import com.santiagoosorio.holocron.data.model.Personaje

sealed interface PersonajesUiState {
    object Loading : PersonajesUiState
    data class Success(
        val personajes: List<Personaje>,
        val tieneSiguiente: Boolean = false,
        val cargandoMas: Boolean = false,
        val errorPaginacion: String? = null,
        val esBusqueda: Boolean = false
    ) : PersonajesUiState
    data class Error(val mensaje: String) : PersonajesUiState
    object Empty : PersonajesUiState
}
