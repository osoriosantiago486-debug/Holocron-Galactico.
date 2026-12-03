package com.santiagoosorio.holocron.ui.detalle

import com.santiagoosorio.holocron.data.model.DetallePersonaje

sealed interface DetalleUiState {
    object Loading : DetalleUiState
    data class Success(val detalle: DetallePersonaje) : DetalleUiState
    data class Error(val mensaje: String) : DetalleUiState
}
