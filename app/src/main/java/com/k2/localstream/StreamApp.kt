package com.k2.localstream

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class StreamApp : Application() {

    override fun onCreate() {
        super.onCreate()
    }

}
