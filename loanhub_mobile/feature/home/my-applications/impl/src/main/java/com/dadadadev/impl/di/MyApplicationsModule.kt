package com.dadadadev.impl.di

import com.dadadadev.api.navigation.MyApplicationsScreenContract
import com.dadadadev.impl.domain.file.MyApplicationsFileInteractor
import com.dadadadev.impl.domain.session.MyApplicationsSessionInteractor
import com.dadadadev.impl.domain.usecase.BuildPresentedApplicationsUseCase
import com.dadadadev.impl.network.AndroidConnectivityObserver
import com.dadadadev.impl.network.ConnectivityObserver
import com.dadadadev.impl.presentation.ui.MyApplicationsScreenImpl
import com.dadadadev.impl.presentation.viewmodel.MyApplicationsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val myApplicationsModule = module {
    singleOf(::MyApplicationsScreenImpl).bind<MyApplicationsScreenContract>()
    single<ConnectivityObserver> { AndroidConnectivityObserver(androidContext()) }
    singleOf(::BuildPresentedApplicationsUseCase)
    singleOf(::MyApplicationsFileInteractor)
    singleOf(::MyApplicationsSessionInteractor)
    viewModelOf(::MyApplicationsViewModel)
}
