package com.santiagoosorio.holocron

import android.app.Application
import com.santiagoosorio.holocron.di.AppContainer

class HolocronApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}
