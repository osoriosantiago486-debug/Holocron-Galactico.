package com.santiagoosorio.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PersonajeDto(
    @SerializedName("name") val name: String?,
    @SerializedName("height") val height: String?,
    @SerializedName("mass") val mass: String?,
    @SerializedName("birth_year") val birthYear: String?,
    @SerializedName("gender") val gender: String?,
    @SerializedName("homeworld") val homeworld: String?,
    @SerializedName("films") val films: List<String>?,
    @SerializedName("url") val url: String?
)
