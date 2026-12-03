package com.santiagoosorio.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PeliculaDto(
    @SerializedName("title") val title: String?,
    @SerializedName("episode_id") val episodeId: Int?,
    @SerializedName("director") val director: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("url") val url: String?
)
