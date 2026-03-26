package com.dadadadev.impl.di

import com.dadadadev.api.data.source.SuggestionsRemoteSource
import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.repository.SuggestionsRepository
import com.dadadadev.api.domain.usecase.SuggestUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.impl.domain.repository.SuggestionsRepositoryImpl
import com.dadadadev.impl.domain.usecase.SuggestUseCaseImpl
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.KoinTestRule
import org.koin.test.inject

class SuggestionsDomainKoinTest : KoinTest {

    private val fakeRemoteSource = object : SuggestionsRemoteSource {
        override suspend fun suggest(field: SuggestField, query: String) = emptyList<com.dadadadev.api.domain.model.suggestion.Suggestion>()
    }

    @get:Rule
    val koinTestRule = KoinTestRule.create {
        modules(
            module {
                single<SuggestionsRemoteSource> { fakeRemoteSource }
                singleOf(::SuggestionsRepositoryImpl).bind<SuggestionsRepository>()
                singleOf(::SuggestUseCaseImpl).bind<SuggestUseCase>()
            }
        )
    }

    private val useCase: SuggestUseCase by inject()

    @Test
    fun `koin resolves suggest usecase and repository`() = runBlocking {
        val result = useCase(SuggestField.ADDRESS, "Москва")
        assertTrue(result is AppResult.Success)
    }
}
