package com.dadadadev.loanhub.di

import android.app.Application
import com.dadadadev.impl.di.applicationFormModule
import com.dadadadev.impl.di.applicationViewModule
import com.dadadadev.impl.di.applicationsListModule
import com.dadadadev.impl.di.applicationsModule
import com.dadadadev.impl.di.authModule
import com.dadadadev.impl.di.exchangeModule
import com.dadadadev.impl.di.homeNavigationModule
import com.dadadadev.impl.di.identityModule
import com.dadadadev.impl.di.myApplicationsModule
import com.dadadadev.impl.di.notificationsModule
import com.dadadadev.impl.di.offersListModule
import com.dadadadev.impl.di.partnersModule
import com.dadadadev.impl.di.suggestionsModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin

object InjectorKoin {
    val allModules = listOf(
        // Domains
        applicationsModule,
        suggestionsModule,
        exchangeModule,
        identityModule,
        authModule,
        notificationsModule,
        partnersModule,

        // Features
        homeNavigationModule,
        myApplicationsModule,
        offersListModule,
        applicationViewModule,
        applicationsListModule,
        applicationFormModule,
    )

    fun start(app: Application) {
        startKoin {
            androidLogger()
            androidContext(app)
            modules(allModules)
        }
    }
}
