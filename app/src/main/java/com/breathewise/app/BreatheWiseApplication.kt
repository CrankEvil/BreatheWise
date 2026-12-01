package com.breathewise.app

import android.app.Application
import com.breathewise.app.data.AppContainer

class BreatheWiseApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
