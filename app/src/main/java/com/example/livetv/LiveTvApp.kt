package com.example.livetv

import android.app.Application
import android.os.StrictMode

class LiveTvApp : Application() {
    override fun onCreate() {
        super.onCreate()
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .permitAll()
                .build()
        )
    }
}
