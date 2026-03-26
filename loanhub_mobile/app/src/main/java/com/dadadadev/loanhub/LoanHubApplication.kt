package com.dadadadev.loanhub

import android.app.Application
import com.dadadadev.impl.fcm.NotificationsInitializer
import com.dadadadev.loanhub.di.InjectorKoin
import org.koin.mp.KoinPlatform.getKoin

class LoanHubApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        InjectorKoin.start(this@LoanHubApplication)
        getKoin().get<NotificationsInitializer>().init()
    }
}
