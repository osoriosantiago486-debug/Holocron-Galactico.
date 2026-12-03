package com.santiagoosorio.holocron.data.model

data class DetallePersonaje(
    val id: String,
    val nombre: String,
    val altura: String,
    val peso: String,
    val anioNacimiento: String,
    val genero: String,
    val planetaNatal: String,
    val titulosPeliculas: List<String>
)
