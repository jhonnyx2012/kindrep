package com.jhonnyb.recoveroo

import android.app.Application
import com.jhonnyb.recoveroo.dependencyinjection.initializeDependencyInjection
import org.koin.android.ext.koin.androidContext

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initializeDependencyInjection {
            androidContext(this@MainApplication)
        }
    }
}
