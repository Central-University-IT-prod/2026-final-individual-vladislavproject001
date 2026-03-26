package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.model.ExchangeQuote
import com.dadadadev.api.domain.repository.ExchangeRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant

class GetExchangeRateUseCaseImplTest {

    @Test
    fun `invoke delegates to repository with same arguments`() = runBlocking {
        val expected = AppResult.Success(
            ExchangeQuote(
                fromCode = "USD",
                toCode = "RUB",
                rate = BigDecimal.TEN,
                asOf = Instant.now(),
            )
        )
        val repository = FakeExchangeRepository(expected)
        val useCase = GetExchangeRateUseCaseImpl(repository)

        val result = useCase("usd", "rub")

        assertSame(expected, result)
        assertEquals("usd", repository.lastFrom)
        assertEquals("rub", repository.lastTo)
    }

    private class FakeExchangeRepository(
        private val response: AppResult<ExchangeQuote, CustomDomainError>
    ) : ExchangeRepository {
        var lastFrom: String? = null
        var lastTo: String? = null

        override suspend fun getRate(fromCode: String, toCode: String): AppResult<ExchangeQuote, CustomDomainError> {
            lastFrom = fromCode
            lastTo = toCode
            return response
        }
    }
}
