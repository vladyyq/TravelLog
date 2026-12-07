package com.example.travellog

import android.app.Application
import com.example.travellog.utils.AppPreferences

class TravelLogApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppPreferences.apply(this)
    }
}
