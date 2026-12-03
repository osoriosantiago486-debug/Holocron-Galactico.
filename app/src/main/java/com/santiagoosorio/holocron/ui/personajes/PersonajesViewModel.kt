package com.santiagoosorio.holocron.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.santiagoosorio.holocron.data.model.Personaje
import com.santiagoosorio.holocron.data.repository.StarWarsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PersonajesViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var searchQueryActual = ""
    private var estaCargando = false
    private val listaPersonajesPaginados = mutableListOf<Personaje>()

    init {
        cargarPersonajesInicial()
    }

    fun cargarPersonajesInicial() {
        if (estaCargando) return
        estaCargando = true
        paginaActual = 1
        searchQueryActual = ""
        listaPersonajesPaginados.clear()
        _uiState.value = PersonajesUiState.Loading

        viewModelScope.launch {
            val result = repository.obtenerPersonajes(paginaActual)
            estaCargando = false
            result.fold(
                onSuccess = { page ->
                    if (page.personajes.isEmpty()) {
                        _uiState.value = PersonajesUiState.Empty
                    } else {
                        listaPersonajesPaginados.addAll(page.personajes)
                        _uiState.value = PersonajesUiState.Success(
                            personajes = listaPersonajesPaginados.toList(),
                            tieneSiguiente = page.tieneSiguiente,
                            cargandoMas = false,
                            esBusqueda = false
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.value = PersonajesUiState.Error(
                        error.localizedMessage ?: "Error al cargar personajes. Verifica tu conexión."
                    )
                }
            )
        }
    }

    fun cargarMas() {
        val currentState = _uiState.value
        if (estaCargando || currentState !is PersonajesUiState.Success || !currentState.tieneSiguiente || currentState.esBusqueda) {
            return
        }
        estaCargando = true
        _uiState.value = currentState.copy(cargandoMas = true, errorPaginacion = null)

        viewModelScope.launch {
            val siguientePagina = paginaActual + 1
            val result = repository.obtenerPersonajes(siguientePagina)
            estaCargando = false

            result.fold(
                onSuccess = { page ->
                    paginaActual = siguientePagina
                    listaPersonajesPaginados.addAll(page.personajes)
                    _uiState.value = PersonajesUiState.Success(
                        personajes = listaPersonajesPaginados.toList(),
                        tieneSiguiente = page.tieneSiguiente,
                        cargandoMas = false,
                        esBusqueda = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = currentState.copy(
                        cargandoMas = false,
                        errorPaginacion = "No se pudieron cargar más personajes: ${error.localizedMessage ?: "Error de red"}"
                    )
                }
            )
        }
    }

    fun buscar(query: String) {
        val q = query.trim()
        if (estaCargando) return

        if (q.isEmpty()) {
            cargarPersonajesInicial()
            return
        }

        estaCargando = true
        searchQueryActual = q
        _uiState.value = PersonajesUiState.Loading

        viewModelScope.launch {
            val result = repository.buscarPersonajes(q)
            estaCargando = false

            result.fold(
                onSuccess = { lista ->
                    if (lista.isEmpty()) {
                        _uiState.value = PersonajesUiState.Empty
                    } else {
                        _uiState.value = PersonajesUiState.Success(
                            personajes = lista,
                            tieneSiguiente = false,
                            cargandoMas = false,
                            esBusqueda = true
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.value = PersonajesUiState.Error(
                        error.localizedMessage ?: "Error en la búsqueda. Verifica tu conexión."
                    )
                }
            )
        }
    }

    fun reintentar() {
        if (searchQueryActual.isNotEmpty()) {
            buscar(searchQueryActual)
        } else if (paginaActual > 1 && listaPersonajesPaginados.isNotEmpty()) {
            cargarMas()
        } else {
            cargarPersonajesInicial()
        }
    }

    class Factory(
        private val repository: StarWarsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PersonajesViewModel::class.java)) {
                return PersonajesViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
