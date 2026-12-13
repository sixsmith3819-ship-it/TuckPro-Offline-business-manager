package com.tuckpro

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * TuckPro Application class.
 * Entry point for the application with Hilt dependency injection initialization.
 */
@HiltAndroidApp
class TuckProApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
