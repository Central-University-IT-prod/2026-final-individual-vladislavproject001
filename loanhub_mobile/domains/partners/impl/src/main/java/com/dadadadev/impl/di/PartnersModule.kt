package com.dadadadev.impl.di

import com.dadadadev.api.data.source.PartnersRemoteSource
import com.dadadadev.api.domain.repository.PartnersRepository
import com.dadadadev.api.domain.usecase.SearchPartnersUseCase
import com.dadadadev.common.Constants
import com.dadadadev.impl.data.source.PartnersRemoteSourceImpl
import com.dadadadev.impl.domain.repository.PartnersRepositoryImpl
import com.dadadadev.impl.domain.usecase.SearchPartnersUseCaseImpl
import com.dadadadev.network.HttpClientFactory
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val partnersModule = module {
    single(named("backendPartnersClient")) {
        HttpClientFactory.create(baseUrl = Constants.BACKEND_BASE_URL)
    }

    single<PartnersRemoteSource> {
        PartnersRemoteSourceImpl(
            client = get(named("backendPartnersClient")),
            getSavedAuthTokenUseCase = get(),
        )
    }

    singleOf(::PartnersRepositoryImpl).bind<PartnersRepository>()
    singleOf(::SearchPartnersUseCaseImpl).bind<SearchPartnersUseCase>()
}
