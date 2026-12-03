package com.santiagoosorio.holocron.di

import com.santiagoosorio.holocron.data.remote.RetrofitClient
import com.santiagoosorio.holocron.data.repository.StarWarsRepository

class AppContainer {
    private val apiService by lazy {
        RetrofitClient.apiService
    }

    val starWarsRepository: StarWarsRepository by lazy {
        StarWarsRepository(apiService)
    }
}
