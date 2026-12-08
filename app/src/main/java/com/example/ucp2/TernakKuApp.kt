package com.example.ucp2

import android.app.Application
import com.example.ucp2.di.AppContainer

class TernakKuApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
