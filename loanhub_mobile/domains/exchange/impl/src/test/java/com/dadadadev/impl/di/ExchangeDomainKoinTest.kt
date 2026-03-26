package com.dadadadev.impl.di

import com.dadadadev.api.data.source.ExchangeRemoteSource
import com.dadadadev.api.domain.repository.ExchangeRepository
import com.dadadadev.api.domain.usecase.GetExchangeRateUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.impl.domain.repository.ExchangeRepositoryImpl
import com.dadadadev.impl.domain.usecase.GetExchangeRateUseCaseImpl
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.KoinTestRule
import org.koin.test.inject

class ExchangeDomainKoinTest : KoinTest {

    private val fakeRemoteSource = object : ExchangeRemoteSource {
        override suspend fun fetchRate(fromCode: String, toCode: String): Double = 75.0
    }

    @get:Rule
    val koinTestRule = KoinTestRule.create {
        modules(
            module {
                single<ExchangeRemoteSource> { fakeRemoteSource }
                singleOf(::ExchangeRepositoryImpl).bind<ExchangeRepository>()
                singleOf(::GetExchangeRateUseCaseImpl).bind<GetExchangeRateUseCase>()
            }
        )
    }

    private val useCase: GetExchangeRateUseCase by inject()

    @Test
    fun `koin resolves usecase and dependencies`() = runBlocking {
        val result = useCase("USD", "RUB")

        assertTrue(result is AppResult.Success)
        val quote = (result as AppResult.Success).data
        assertEquals("USD", quote.fromCode)
        assertEquals("RUB", quote.toCode)
    }
}
