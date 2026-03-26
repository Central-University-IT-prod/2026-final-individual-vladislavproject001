package com.dadadadev.impl.di

import com.dadadadev.api.data.source.AuthLocalSource
import com.dadadadev.api.data.source.AuthRemoteSource
import com.dadadadev.api.domain.repository.AuthRepository
import com.dadadadev.api.domain.usecase.ClearAuthTokenUseCase
import com.dadadadev.api.domain.usecase.GetSavedAuthTokenUseCase
import com.dadadadev.api.domain.usecase.RegisterGuestUseCase
import com.dadadadev.common.Constants
import com.dadadadev.impl.data.local.AuthLocalSourceImpl
import com.dadadadev.impl.data.remote.AuthRemoteSourceImpl
import com.dadadadev.impl.domain.repository.AuthRepositoryImpl
import com.dadadadev.impl.domain.usecase.ClearAuthTokenUseCaseImpl
import com.dadadadev.impl.domain.usecase.GetSavedAuthTokenUseCaseImpl
import com.dadadadev.impl.domain.usecase.RegisterGuestUseCaseImpl
import com.dadadadev.network.HttpClientFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val authModule = module {
    single(named("authClient")) {
        HttpClientFactory.create(baseUrl = Constants.BACKEND_BASE_URL)
    }

    single<AuthRemoteSource> {
        AuthRemoteSourceImpl(get(named("authClient")))
    }

    single<AuthLocalSource> {
        AuthLocalSourceImpl(androidContext())
    }

    singleOf(::AuthRepositoryImpl).bind<AuthRepository>()

    singleOf(::RegisterGuestUseCaseImpl).bind<RegisterGuestUseCase>()
    singleOf(::GetSavedAuthTokenUseCaseImpl).bind<GetSavedAuthTokenUseCase>()
    singleOf(::ClearAuthTokenUseCaseImpl).bind<ClearAuthTokenUseCase>()
}
