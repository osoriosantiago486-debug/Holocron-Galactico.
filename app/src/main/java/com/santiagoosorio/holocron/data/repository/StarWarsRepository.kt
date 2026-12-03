package com.santiagoosorio.holocron.data.repository

import com.santiagoosorio.holocron.data.mapper.extractIdFromUrl
import com.santiagoosorio.holocron.data.mapper.toDetailDomain
import com.santiagoosorio.holocron.data.mapper.toDomain
import com.santiagoosorio.holocron.data.model.DetallePersonaje
import com.santiagoosorio.holocron.data.model.Pelicula
import com.santiagoosorio.holocron.data.model.Personaje
import com.santiagoosorio.holocron.data.model.PersonajePage
import com.santiagoosorio.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class StarWarsRepository(
    private val apiService: StarWarsApiService
) {
    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerPersonajes(page: Int): Result<PersonajePage> = safeCall {
        val pageDto = apiService.getPeople(page)
        val personajes = pageDto.results.map { it.toDomain() }
        val tieneSiguiente = pageDto.next != null
        PersonajePage(personajes = personajes, tieneSiguiente = tieneSiguiente)
    }

    suspend fun buscarPersonajes(query: String): Result<List<Personaje>> = safeCall {
        val pageDto = apiService.searchPeople(query)
        pageDto.results.map { it.toDomain() }
    }

    suspend fun obtenerDetalle(id: String): Result<DetallePersonaje> = safeCall {
        val personajeDto = apiService.getPersonajeDetail(id)

        coroutineScope {
            val planetId = extractIdFromUrl(personajeDto.homeworld)
            val planetaDeferred = async {
                if (planetId.isNotEmpty()) {
                    try {
                        val planetDto = apiService.getPlaneta(planetId)
                        planetDto.name ?: "Desconocido"
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        "Desconocido"
                    }
                } else {
                    "Desconocido"
                }
            }

            val filmUrls = personajeDto.films ?: emptyList()
            val peliculasDeferred = filmUrls.map { filmUrl ->
                async {
                    val filmId = extractIdFromUrl(filmUrl)
                    if (filmId.isNotEmpty()) {
                        try {
                            val filmDto = apiService.getFilmDetail(filmId)
                            filmDto.title ?: "Película desconocida"
                        } catch (e: Exception) {
                            if (e is CancellationException) throw e
                            "Película desconocida"
                        }
                    } else {
                        "Película desconocida"
                    }
                }
            }

            val planetaNombre = planetaDeferred.await()
            val titulosPeliculas = peliculasDeferred.awaitAll()

            personajeDto.toDetailDomain(planetaNombre, titulosPeliculas)
        }
    }

    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        val pageDto = apiService.getFilms()
        val peliculas = pageDto.results.map { it.toDomain() }
        peliculas.sortedBy { it.episodio }
    }
}
