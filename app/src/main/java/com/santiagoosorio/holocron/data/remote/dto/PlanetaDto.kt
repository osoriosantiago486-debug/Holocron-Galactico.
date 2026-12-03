package com.santiagoosorio.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PlanetaDto(
    @SerializedName("name") val name: String?,
    @SerializedName("climate") val climate: String?,
    @SerializedName("terrain") val terrain: String?,
    @SerializedName("population") val population: String?,
    @SerializedName("url") val url: String?
)
