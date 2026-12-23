package com.example.hemostock.repositori

import android.app.Application

class AplikasiHemoStock : Application() {
    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = ContainerApp(this)
    }
}