package com.dadadadev.loanhub_manager

import android.app.Application
import com.dadadadev.loanhub_manager.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LoanHubApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@LoanHubApplication)
            modules(appModules)
        }
    }
}
