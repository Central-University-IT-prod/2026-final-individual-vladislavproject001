package com.dadadadev.impl.di

import com.dadadadev.api.data.source.SuggestionsRemoteSource
import com.dadadadev.api.domain.repository.SuggestionsRepository
import com.dadadadev.api.domain.usecase.SuggestUseCase
import com.dadadadev.common.Constants
import com.dadadadev.impl.data.source.SuggestionsRemoteSourceImpl
import com.dadadadev.impl.domain.repository.SuggestionsRepositoryImpl
import com.dadadadev.impl.domain.usecase.SuggestUseCaseImpl
import com.dadadadev.network.HttpClientFactory
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val suggestionsModule = module {
    single(named("dadataClient")) {
        HttpClientFactory.create(
            baseUrl = "https://suggestions.dadata.ru/suggestions/api/4_1/rs/suggest/",
            authToken = Constants.DADATA_TOKEN
        )
    }

    single<SuggestionsRemoteSource> {
        SuggestionsRemoteSourceImpl(get(named("dadataClient")))
    }

    // Repositories
    singleOf(::SuggestionsRepositoryImpl).bind<SuggestionsRepository>()

    // UseCases
    singleOf(::SuggestUseCaseImpl).bind<SuggestUseCase>()
}
