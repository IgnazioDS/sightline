package com.example.sightline.platform

import android.app.Application
import com.example.sightline.mainApp
import com.pico.spatial.ui.foundation.dsl.launch

class SightlineApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
