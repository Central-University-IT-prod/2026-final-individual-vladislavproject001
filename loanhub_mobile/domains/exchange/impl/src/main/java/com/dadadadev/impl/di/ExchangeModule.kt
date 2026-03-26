package com.dadadadev.impl.di

import com.dadadadev.api.data.source.ExchangeRemoteSource
import com.dadadadev.api.domain.repository.ExchangeRepository
import com.dadadadev.api.domain.usecase.GetExchangeRateUseCase
import com.dadadadev.common.Constants
import com.dadadadev.impl.data.source.UniRateRemoteSourceImpl
import com.dadadadev.impl.domain.repository.ExchangeRepositoryImpl
import com.dadadadev.impl.domain.usecase.GetExchangeRateUseCaseImpl
import com.dadadadev.network.AuthLocation
import com.dadadadev.network.HttpClientFactory
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val exchangeModule = module {
    single(named("unirateClient")) {
        HttpClientFactory.create(
            baseUrl = "https://unirateapi.com/api/",
            authLocation = AuthLocation.QUERY,
            authTokenKey = "api_key",
            authToken = Constants.UNIRATE_TOKEN,
        )
    }

    single<ExchangeRemoteSource> {
        UniRateRemoteSourceImpl(get(named("unirateClient")))
    }

    singleOf(::ExchangeRepositoryImpl).bind<ExchangeRepository>()
    singleOf(::GetExchangeRateUseCaseImpl).bind<GetExchangeRateUseCase>()
}
