package com.zanqy.kasku

import android.app.Application

class KaskuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: KaskuApp
            private set
    }
}
