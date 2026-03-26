package com.dadadadev.impl.di

import com.dadadadev.api.data.source.NotificationsRemoteSource
import com.dadadadev.api.domain.repository.NotificationsRepository
import com.dadadadev.api.domain.usecase.SendFcmTokenUseCase
import com.dadadadev.common.Constants
import com.dadadadev.impl.data.source.NotificationsRemoteSourceImpl
import com.dadadadev.impl.domain.repository.NotificationsRepositoryImpl
import com.dadadadev.impl.domain.usecase.SendFcmTokenUseCaseImpl
import com.dadadadev.impl.fcm.NotificationsInitializer
import com.dadadadev.network.HttpClientFactory
import com.google.firebase.messaging.FirebaseMessaging
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val notificationsModule = module {
    single(named("backendNotificationsClient")) {
        HttpClientFactory.create(baseUrl = Constants.BACKEND_BASE_URL)
    }

    single<NotificationsRemoteSource> {
        NotificationsRemoteSourceImpl(
            client = get(named("backendNotificationsClient")),
            getSavedAuthTokenUseCase = get(),
        )
    }

    single { FirebaseMessaging.getInstance() }
    single { NotificationsInitializer(androidContext()) }

    singleOf(::NotificationsRepositoryImpl).bind<NotificationsRepository>()
    singleOf(::SendFcmTokenUseCaseImpl).bind<SendFcmTokenUseCase>()
}
