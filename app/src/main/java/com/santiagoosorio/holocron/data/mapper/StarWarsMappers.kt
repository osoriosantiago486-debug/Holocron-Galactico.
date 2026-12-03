package com.santiagoosorio.holocron.data.mapper

import com.santiagoosorio.holocron.data.model.DetallePersonaje
import com.santiagoosorio.holocron.data.model.Pelicula
import com.santiagoosorio.holocron.data.model.Personaje
import com.santiagoosorio.holocron.data.remote.dto.PeliculaDto
import com.santiagoosorio.holocron.data.remote.dto.PersonajeDto

fun extractIdFromUrl(url: String?): String {
    if (url.isNullOrBlank()) return ""
    return url.trimEnd('/').substringAfterLast('/')
}

fun cleanValue(value: String?, fallback: String = "Desconocido"): String {
    if (value.isNullOrBlank() ||
        value.equals("unknown", ignoreCase = true) ||
        value.equals("n/a", ignoreCase = true) ||
        value.equals("none", ignoreCase = true)
    ) {
        return fallback
    }
    return value.trim()
}

fun PersonajeDto.toDomain(): Personaje {
    return Personaje(
        id = extractIdFromUrl(url),
        nombre = cleanValue(name, "Sin nombre"),
        genero = cleanValue(gender, "Desconocido")
    )
}

fun PersonajeDto.toDetailDomain(planetaNatal: String, titulosPeliculas: List<String>): DetallePersonaje {
    val h = cleanValue(height)
    val m = cleanValue(mass)
    return DetallePersonaje(
        id = extractIdFromUrl(url),
        nombre = cleanValue(name, "Sin nombre"),
        altura = if (h != "Desconocido") "$h cm" else "Desconocida",
        peso = if (m != "Desconocido") "$m kg" else "Desconocido",
        anioNacimiento = cleanValue(birthYear),
        genero = cleanValue(gender),
        planetaNatal = cleanValue(planetaNatal),
        titulosPeliculas = titulosPeliculas.ifEmpty { listOf("Ninguna película registrada") }
    )
}

fun PeliculaDto.toDomain(): Pelicula {
    return Pelicula(
        id = extractIdFromUrl(url),
        titulo = cleanValue(title, "Sin título"),
        episodio = episodeId ?: 0,
        director = cleanValue(director, "Desconocido"),
        fechaEstreno = cleanValue(releaseDate, "Desconocida")
    )
}
