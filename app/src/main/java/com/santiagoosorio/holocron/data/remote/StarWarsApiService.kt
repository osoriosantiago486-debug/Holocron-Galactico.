package com.santiagoosorio.holocron.data.remote

import com.santiagoosorio.holocron.data.remote.dto.PageDto
import com.santiagoosorio.holocron.data.remote.dto.PeliculaDto
import com.santiagoosorio.holocron.data.remote.dto.PersonajeDto
import com.santiagoosorio.holocron.data.remote.dto.PlanetaDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StarWarsApiService {
    @GET("people/")
    suspend fun getPeople(@Query("page") page: Int? = null): PageDto<PersonajeDto>

    @GET("people/")
    suspend fun searchPeople(@Query("search") query: String): PageDto<PersonajeDto>

    @GET("people/{id}/")
    suspend fun getPersonajeDetail(@Path("id") id: String): PersonajeDto

    @GET("planets/{id}/")
    suspend fun getPlaneta(@Path("id") id: String): PlanetaDto

    @GET("films/")
    suspend fun getFilms(): PageDto<PeliculaDto>

    @GET("films/{id}/")
    suspend fun getFilmDetail(@Path("id") id: String): PeliculaDto
}
